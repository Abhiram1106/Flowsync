package com.flowsync.search;
import com.flowsync.common.QueryOptions;
import com.flowsync.incident.Incident;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.project.Project;
import com.flowsync.run.PipelineRun;
import com.flowsync.security.*;
import java.util.*;
import java.util.regex.Pattern;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Service;
@Service
public class SearchService{
 private final MongoTemplate mongo;private final ResourceAccessGuard guard;
 public SearchService(MongoTemplate mongo,ResourceAccessGuard guard){this.mongo=mongo;this.guard=guard;}
 public SearchDtos.Results search(String text,UserPrincipal user){
  String term=QueryOptions.search(text);if(term.isEmpty())return new SearchDtos.Results(List.of(),List.of(),List.of(),List.of());
  Pattern pattern=QueryOptions.literalSearch(term);List<String> ids=guard.accessibleProjectIds(user);
  var projects=mongo.find(Query.query(Criteria.where("id").in(ids).orOperator(Criteria.where("name").regex(pattern),Criteria.where("description").regex(pattern))).limit(8),Project.class)
   .stream().map(p->new SearchDtos.Hit(p.getId(),p.getName(),p.getSlug(),"/projects/"+p.getId())).toList();
  var pipelines=mongo.find(Query.query(Criteria.where("projectId").in(ids).orOperator(Criteria.where("name").regex(pattern),Criteria.where("repositoryName").regex(pattern))).limit(8),Pipeline.class)
   .stream().map(p->new SearchDtos.Hit(p.getId(),p.getName(),p.getEnvironment().name(),"/pipelines/"+p.getId())).toList();
  var runs=mongo.find(Query.query(Criteria.where("projectId").in(ids).orOperator(Criteria.where("externalRunId").regex(pattern),Criteria.where("branch").regex(pattern),Criteria.where("commitSha").regex(pattern))).limit(8),PipelineRun.class)
   .stream().map(r->new SearchDtos.Hit(r.getId(),r.getExternalRunId(),r.getStatus().name(),"/pipelines/"+r.getPipelineId()+"/runs/"+r.getId())).toList();
  var incidents=mongo.find(Query.query(Criteria.where("projectId").in(ids).and("title").regex(pattern)).limit(8),Incident.class)
   .stream().map(i->new SearchDtos.Hit(i.getId(),i.getTitle(),i.getState().name(),"/incidents/"+i.getId())).toList();
  return new SearchDtos.Results(projects,pipelines,runs,incidents);
 }
}
