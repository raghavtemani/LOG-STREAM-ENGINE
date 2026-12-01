package com.logstream.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="log_records", indexes={@Index(columnList="timestamp"),@Index(columnList="level"),@Index(columnList="service")})
public class LogRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public Instant timestamp;
 @Column(nullable=false) public String level;
 @Column(nullable=false,length=300) public String service;
 public String environment;
 @Column(nullable=false,length=8000) public String message;
 public String sourceName;
 public String traceId;
 @Column(length=4000) public String metadataJson;
 public boolean sampled=true;
 public Instant ingestedAt=Instant.now();
 public LogRecord() {}
}
