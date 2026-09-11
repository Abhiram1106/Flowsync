package com.flowsync.run;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface PipelineRunRepository extends MongoRepository<PipelineRun,String>{
    Optional<PipelineRun> findByPipelineIdAndExternalRunId(String pipelineId,String externalRunId);
}
