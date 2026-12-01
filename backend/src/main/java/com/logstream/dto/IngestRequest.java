package com.logstream.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Map;
public record IngestRequest(
 @NotBlank String sourceName, @NotBlank String service, String environment,
 @NotBlank @Pattern(regexp="(?i)TRACE|DEBUG|INFO|WARN|ERROR|FATAL") String level,
 @NotBlank @Size(max=8000) String message, String traceId, Instant timestamp, Map<String,Object> metadata) {}
