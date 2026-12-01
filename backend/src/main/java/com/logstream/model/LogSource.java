package com.logstream.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="log_sources")
public class LogSource {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true) public String name;
 public String service; public String environment; public boolean enabled=true;
 public Instant createdAt=Instant.now();
 public LogSource() {}
}
