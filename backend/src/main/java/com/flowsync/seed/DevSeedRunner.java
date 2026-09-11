package com.flowsync.seed;
import com.flowsync.auth.*;
import com.flowsync.common.*;
import com.flowsync.config.FlowSyncProperties;
import com.flowsync.incident.Incident;
import com.flowsync.notification.Notification;
import com.flowsync.pipeline.Pipeline;
import com.flowsync.project.Project;
import com.flowsync.run.*;
import com.flowsync.security.*;
import java.time.*;
import java.util.*;
import org.slf4j.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
@Component @Profile("dev")
@ConditionalOnProperty(name="flowsync.seed.enabled",havingValue="true")
public class DevSeedRunner implements ApplicationRunner{
 private static final Logger LOG=LoggerFactory.getLogger(DevSeedRunner.class);
 private final MongoTemplate mongo;private final PasswordEncoder passwords;private final CryptoService crypto;
 private final FlowSyncProperties properties;private final Clock clock;private final TransactionTemplate tx;
 public DevSeedRunner(MongoTemplate mongo,PasswordEncoder passwords,CryptoService crypto,FlowSyncProperties properties,Clock clock,
  org.springframework.data.mongodb.MongoTransactionManager manager){this.mongo=mongo;this.passwords=passwords;this.crypto=crypto;this.properties=properties;this.clock=clock;this.tx=new TransactionTemplate(manager);}
 @Override public void run(ApplicationArguments args){
  LOG.warn("*** DEVELOPMENT SEED DATA — DO NOT ENABLE IN PRODUCTION ***");
  if(mongo.exists(Query.query(Criteria.where("seed").is(true)),User.class)){LOG.info("Development seed already present");return;}
  tx.executeWithoutResult(s->seed());LOG.info("Development dataset created. Credentials come from configured seed environment variables and are not logged.");
 }
 private void seed(){
  User admin=user("Development Admin",properties.getSeed().getAdminEmail(),properties.getSeed().getAdminPassword(),Role.ADMIN,
   !mongo.exists(Query.query(Criteria.where("bootstrapAdmin").is(true)),User.class));
  User user=user("Development User",properties.getSeed().getUserEmail(),properties.getSeed().getUserPassword(),Role.USER,false);
  List<Project> projects=new ArrayList<>();
  for(int i=0;i<3;i++){
   Project p=new Project();p.setSeed(true);p.setOwnerId(i==2?user.getId():admin.getId());p.setName("[Seed] Project "+(i+1));
   p.setDescription("Explicitly labelled development demonstration data");p.setSlug("seed-project-"+(i+1));mongo.insert(p);projects.add(p);
  }
  for(int i=0;i<7;i++){
   Project project=projects.get(i%3);Pipeline p=new Pipeline();p.setSeed(true);p.setProjectId(project.getId());p.setName("[Seed] Pipeline "+(i+1));
   p.setRepositoryOwner("flowsync-seed");p.setRepositoryName("example-"+(i+1));p.setWorkflowName("ci.yml");
   p.setEnvironment(Pipeline.Environment.values()[i%3]);String secret=crypto.randomToken();
   p.setWebhookSecretEncrypted(crypto.encrypt(secret));p.setWebhookSecretLast4(secret.substring(secret.length()-4));p.setIngestTokenHash(crypto.sha256(crypto.randomToken()));mongo.insert(p);
   List<PipelineRun> records=new ArrayList<>();
   for(int j=0;j<28;j++){
    PipelineRun r=new PipelineRun();r.setSeed(true);r.setPipelineId(p.getId());r.setProjectId(project.getId());r.setEnvironment(p.getEnvironment());
    r.setExternalRunId("seed-"+i+"-"+j);r.setStatus(PipelineStatus.SUCCESS);
    if(i==0&&j>=25||i==1&&j>=24&&j<=26||i>2&&j%9==0)r.setStatus(PipelineStatus.FAILED);
    r.setStartedAt(clock.instant().minusSeconds((28-j)*7200L));r.setOrderingAt(r.getStartedAt());
    long duration=i==2&&j>=25?210:60+(j%3)*5;r.setDurationSeconds(duration);r.setCompletedAt(r.getStartedAt().plusSeconds(duration));
    r.setBranch("main");r.setCommitSha(String.format("%040x",i*100+j+1));r.setCommitMessage("[Seed] Demonstration commit");
    r.setTriggeredBy("development-seed");r.setRawStatus("completed");r.setRawConclusion(r.getStatus()==PipelineStatus.SUCCESS?"success":"failure");mongo.insert(r);records.add(r);
    PipelineRunLog log=new PipelineRunLog();log.setSeed(true);log.setPipelineRunId(r.getId());log.setPipelineId(p.getId());log.setProjectId(project.getId());
    log.setStatus(r.getStatus());log.setMessage("[Seed] Stored development execution");log.setRawPayload(new org.bson.Document("seed",true));mongo.insert(log);
   }
   if(i==0){
    Incident incident=new Incident();incident.setSeed(true);incident.setPipelineId(p.getId());incident.setProjectId(project.getId());incident.setEnvironment(p.getEnvironment());
    incident.setTitle("[Seed] Repeated pipeline failures");incident.setFailureCount(3);incident.setFirstFailureRunId(records.get(25).getId());incident.setFirstOccurredAt(records.get(25).getStartedAt());
    incident.setLatestFailureRunId(records.get(27).getId());incident.setLatestOccurredAt(records.get(27).getStartedAt());mongo.insert(incident);
    notification(project,p,records.getLast(),"INCIDENT_CREATED",Notification.Severity.CRITICAL,"[Seed] Three consecutive persisted failures",incident.getId());
   }
   if(i==1)notification(project,p,records.getLast(),"PIPELINE_RECOVERED",Notification.Severity.INFO,"[Seed] Recovered after three persisted failures",null);
  }
 }
 private User user(String name,String email,String password,Role role,boolean bootstrap){
  User user=new User();user.setSeed(true);user.setName(name);user.setEmail(email.strip().toLowerCase(Locale.ROOT));user.setPasswordHash(passwords.encode(password));
  user.setRole(role);user.setBootstrapAdmin(bootstrap);mongo.insert(user);return user;
 }
 private void notification(Project project,Pipeline pipeline,PipelineRun run,String type,Notification.Severity severity,String message,String incidentId){
  Notification n=new Notification();n.setSeed(true);n.setUserId(project.getOwnerId());n.setProjectId(project.getId());n.setPipelineId(pipeline.getId());n.setRunId(run.getId());
  n.setIncidentId(incidentId);n.setTitle(pipeline.getName());n.setType(type);n.setSeverity(severity);n.setMessage(message);n.setEffectKey("seed:"+pipeline.getId());mongo.insert(n);
 }
}
