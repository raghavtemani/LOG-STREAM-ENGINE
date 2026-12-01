package com.logstream.model;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;
import java.time.Instant;
@Document(indexName="logstream-logs")
public class LogDocument {
 @Id public String id;
 @Field(type=FieldType.Date) public Instant timestamp;
 @Field(type=FieldType.Keyword) public String level;
 @Field(type=FieldType.Keyword) public String service;
 @Field(type=FieldType.Keyword) public String environment;
 @Field(type=FieldType.Text) public String message;
 @Field(type=FieldType.Keyword) public String sourceName;
 @Field(type=FieldType.Keyword) public String traceId;
 public LogDocument() {}
 public LogDocument(LogRecord r) { id=String.valueOf(r.id); timestamp=r.timestamp; level=r.level; service=r.service; environment=r.environment; message=r.message; sourceName=r.sourceName; traceId=r.traceId; }
}
