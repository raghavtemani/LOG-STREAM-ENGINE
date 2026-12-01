package com.logstream.repo;
import com.logstream.model.LogDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
public interface LogDocumentRepository extends ElasticsearchRepository<LogDocument,String> {}
