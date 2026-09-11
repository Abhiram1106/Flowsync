package com.flowsync.incident;
import java.util.List;import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface IncidentRepository extends MongoRepository<Incident,String>{
 Optional<Incident> findFirstByPipelineIdAndStateIn(String pipelineId,List<Incident.State> states);
}
