package com.logstream.controller;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logstream.dto.IngestRequest; import com.logstream.model.*;
import com.logstream.repo.*; import com.logstream.service.LogProcessingService;
import jakarta.validation.Valid; import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.redis.core.StringRedisTemplate;
import java.time.*; import java.util.*; import java.util.concurrent.*;
@RestController @RequestMapping("/api/v1/logs")
public class LogController {
 private final LogRecordRepository repo; private final LogProcessingService processor; private final ObjectMapper mapper; private final StringRedisTemplate redis;
 private volatile int samplePercent=100; private final ConcurrentLinkedQueue<Map<String,Object>> live=new ConcurrentLinkedQueue<>();
 public LogController(LogRecordRepository r,LogProcessingService p,ObjectMapper m,StringRedisTemplate redis){repo=r;processor=p;mapper=m;this.redis=redis;}
 @PostMapping("/ingest") public Map<String,Object> ingest(@Valid @RequestBody IngestRequest req){
  if(!processor.shouldKeep(req.level().toUpperCase(),samplePercent)){processor.sampledOut.incrementAndGet();return Map.of("status","sampled_out");}
  LogRecord r=toRecord(req);
  try { processor.process(r); return Map.of("status","queued","message","Log accepted for asynchronous processing"); }
  catch(RejectedExecutionException ex){throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Processing queue is full; retry with backoff");}
 }
 @PostMapping("/ingest/batch") public Map<String,Object> batch(@Valid @RequestBody List<@Valid IngestRequest> reqs){
  if(reqs.size()>500)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Maximum batch size is 500");
  int queued=0,dropped=0; for(var r:reqs){if(!processor.shouldKeep(r.level().toUpperCase(),samplePercent)){dropped++;processor.sampledOut.incrementAndGet();continue;} try{processor.process(toRecord(r));queued++;}catch(RejectedExecutionException e){throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Processing queue is full");}}
  return Map.of("queued",queued,"sampledOut",dropped);
 }
 private LogRecord toRecord(IngestRequest q){LogRecord r=new LogRecord();r.timestamp=q.timestamp()==null?Instant.now():q.timestamp();r.level=q.level().toUpperCase();r.service=q.service();r.environment=q.environment();r.message=q.message(); r.sourceName=q.sourceName(); r.traceId=q.traceId(); try{r.metadataJson=mapper.writeValueAsString(q.metadata()==null?Map.of():q.metadata());}catch(Exception ignored){}return r;}
 @GetMapping public List<LogRecord> list(@RequestParam(required=false) String level,@RequestParam(required=false) String service,@RequestParam(defaultValue="") String q){
  List<LogRecord> all=level!=null?repo.findTop500ByLevelOrderByTimestampDesc(level.toUpperCase()):service!=null?repo.findTop500ByServiceOrderByTimestampDesc(service):repo.findTop500ByOrderByTimestampDesc();
  if(q.isBlank())return all; String needle=q.toLowerCase(); return all.stream().filter(x->x.message.toLowerCase().contains(needle)||x.service.toLowerCase().contains(needle)).toList();
 }
 @GetMapping("/stats") public Map<String,Object> stats(){
  Map<String,Object> m=new LinkedHashMap<>();m.put("total",repo.count());m.put("info",repo.countByLevel("INFO"));m.put("warn",repo.countByLevel("WARN"));m.put("error",repo.countByLevel("ERROR"));m.put("fatal",repo.countByLevel("FATAL"));m.put("last24h",repo.countByTimestampAfter(Instant.now().minus(Duration.ofHours(24))));m.put("acceptedSinceStart",processor.getAccepted());m.put("sampledOut",processor.sampledOut.get());m.put("failed",processor.failed.get());return m;
 }
 @GetMapping("/sampling") public Map<String,Object> sampling(){return Map.of("defaultPercent",samplePercent,"errorAndFatalAlwaysRetained",true);}
 @PutMapping("/sampling") public Map<String,Object> setSampling(@RequestBody Map<String,Integer> body){int p=body.getOrDefault("defaultPercent",100);if(p<0||p>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Percentage must be 0-100");samplePercent=p;return sampling();}
}
