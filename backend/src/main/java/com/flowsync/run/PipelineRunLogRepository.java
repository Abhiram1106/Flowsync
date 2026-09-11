package com.flowsync.run;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface PipelineRunLogRepository extends MongoRepository<PipelineRunLog,String>{}
