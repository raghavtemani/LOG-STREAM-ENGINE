package com.logstream.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.logstream.model.*;
import com.logstream.repo.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
@Service
public class LogProcessingService {
 private final LogRecordRepository records; private final LogDocumentRepository docs; private final StringRedisTemplate redis; private final ObjectMapper mapper; private final ElasticsearchOperations elastic;
 public final AtomicLong accepted=new AtomicLong(), sampledOut=new AtomicLong(), failed=new AtomicLong();
 public LogProcessingService(LogRecordRepository r,LogDocumentRepository d,StringRedisTemplate redis,ObjectMapper m,ElasticsearchOperations e){this.records=r;this.docs=d;this.redis=redis;this.mapper=m;this.elastic=e;}
 public boolean shouldKeep(String level,int pct){ if("ERROR".equals(level)||"FATAL".equals(level))return true; return pct>=100 || (pct>0 && java.util.concurrent.ThreadLocalRandom.current().nextInt(100)<pct); }
 @Async("logExecutor") public void process(LogRecord r) {
  try {
   r.ingestedAt=Instant.now(); records.save(r);
   try { docs.save(new LogDocument(r)); } catch(Exception esFailure) { failed.incrementAndGet(); }
   redis.delete("logstream:stats"); accepted.incrementAndGet();
  } catch(Exception e){failed.incrementAndGet();}
 }
 public long getAccepted(){return accepted.get();}
}
