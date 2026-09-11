package com.flowsync.pipeline;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface PipelineRepository extends MongoRepository<Pipeline,String> {
    List<Pipeline> findByProjectId(String projectId);
    List<Pipeline> findByRepositoryOwnerAndRepositoryName(String repositoryOwner,String repositoryName);
}
