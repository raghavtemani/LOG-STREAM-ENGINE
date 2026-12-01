package com.logstream.repo;
import com.logstream.model.LogRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
public interface LogRecordRepository extends JpaRepository<LogRecord,Long> {
 long countByLevel(String level);
 long countByTimestampAfter(Instant time);
 List<LogRecord> findTop500ByOrderByTimestampDesc();
 List<LogRecord> findTop500ByLevelOrderByTimestampDesc(String level);
 List<LogRecord> findTop500ByServiceOrderByTimestampDesc(String service);
}
