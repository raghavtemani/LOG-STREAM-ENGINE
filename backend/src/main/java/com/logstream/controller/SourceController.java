package com.logstream.controller;
import com.logstream.model.LogSource; import com.logstream.repo.LogSourceRepository;
import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/v1/sources")
public class SourceController {
 private final LogSourceRepository repo; public SourceController(LogSourceRepository r){repo=r;}
 @GetMapping public List<LogSource> all(){return repo.findAll();}
 @PostMapping public LogSource create(@RequestBody LogSource s){return repo.save(s);}
}
