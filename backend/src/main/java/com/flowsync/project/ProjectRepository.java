package com.flowsync.project;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface ProjectRepository extends MongoRepository<Project, String> {
    boolean existsByOwnerIdAndSlug(String ownerId, String slug);
}
