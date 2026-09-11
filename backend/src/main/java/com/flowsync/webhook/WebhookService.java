package com.flowsync.webhook;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowsync.common.*;
import com.flowsync.config.IngestionMetrics;
import com.flowsync.pipeline.*;
import com.flowsync.run.*;
import com.flowsync.security.CryptoService;
import jakarta.validation.Validator;
import java.time.*;
import java.util.*;
import org.springframework.dao.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;
@Service
public class WebhookService{
 private final ObjectMapper mapper;private final Redactor redactor;private final PipelineRepository pipelines;
 private final CryptoService crypto;private final SignatureVerifier signatures;private final PipelineRunIngestionService ingestion;
 private final WebhookEventRepository deliveries;private final IngestionMetrics metrics;private final Validator validator;private final Clock clock;
 public WebhookService(ObjectMapper mapper,Redactor redactor,PipelineRepository pipelines,CryptoService crypto,
  SignatureVerifier signatures,PipelineRunIngestionService ingestion,WebhookEventRepository deliveries,IngestionMetrics metrics,Validator validator,Clock clock){
  this.mapper=mapper;this.redactor=redactor;this.pipelines=pipelines;this.crypto=crypto;this.signatures=signatures;
  this.ingestion=ingestion;this.deliveries=deliveries;this.metrics=metrics;this.validator=validator;this.clock=clock;
 }
 public WebhookDtos.Result github(byte[] raw,String event,String signature,String deliveryId){
  metrics.received();long started=System.nanoTime();WebhookEvent audit=attempt(event,deliveryId);Pipeline verified=null;
  try{
   headers(event,signature,deliveryId);
   if(!"workflow_run".equals(event)){audit.setFailureReason("unsupported_event");saveAttempt(audit,202,started);return new WebhookDtos.Result(false,false,false,null);}
   WebhookDtos.GitHubPayload payload=read(raw,WebhookDtos.GitHubPayload.class);
   if(payload.repository()==null||payload.repository().owner()==null||payload.workflowRun()==null
    ||payload.workflowRun().id()==null||payload.workflowRun().id()<1)throw malformed();
   var run=payload.workflowRun();
   for(int retry=0;retry<4;retry++){
    verified=resolve(payload.repository().owner().login(),payload.repository().name(),run.path(),run.name(),raw,signature,null,audit);
    audit.setPipelineId(verified.getId());audit.setRepositoryFullName(verified.getRepositoryOwner()+"/"+verified.getRepositoryName());audit.setSignatureValid(true);
    if(deliveries.existsByDeliveryId(deliveryId))return duplicate(audit,started);
    PipelineStatus status=GitHubStatusMapper.map(run.status(),run.conclusion());
    NormalizedRunEvent normalized=new NormalizedRunEvent(run.id().toString(),status,clean(run.status(),40),clean(run.conclusion(),40),
     clean(run.branch(),200),clean(run.commitSha(),64),run.commit()==null?null:clean(run.commit().message(),2000),
     run.actor()==null?null:clean(run.actor().login(),100),safeUrl(run.url()),run.startedAt(),
     status.terminal()?run.updatedAt():null,run.updatedAt(),status==PipelineStatus.FAILED?clean(run.conclusion(),200):null,
     run.attempt()==null?1:run.attempt(),payload(raw));
    validate(normalized);audit.setDeliveryId(deliveryId);
    try{
     var out=ingestion.ingest(verified,normalized,audit,started);metrics.valid();return new WebhookDtos.Result(true,false,out.changed(),out.runId());
    }catch(DuplicateKeyException e){if(deliveries.existsByDeliveryId(deliveryId))return duplicate(audit,started);if(retry==3)throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT);}
    catch(TransientDataAccessException|TransactionException e){if(retry==3)throw new FlowSyncException(ErrorCode.SERVICE_UNAVAILABLE);}
    catch(FlowSyncException e){if(e.errorCode()!=ErrorCode.RESOURCE_CONFLICT||retry==3)throw e;}
   }
   throw new FlowSyncException(ErrorCode.SERVICE_UNAVAILABLE);
  }catch(FlowSyncException e){reject(audit,e.errorCode(),started);throw e;}
 }
 public WebhookDtos.Result ingest(byte[] raw,String token){
  metrics.received();long started=System.nanoTime();WebhookEvent audit=attempt("direct_ingest",null);
  try{
   if(token==null||!token.matches("[A-Za-z0-9_-]{43}"))throw new FlowSyncException(ErrorCode.INGEST_TOKEN_INVALID);
   WebhookDtos.Ingest data=read(raw,WebhookDtos.Ingest.class);
   if(!validator.validate(data).isEmpty())throw malformed();
   audit.setSuppliedDeliveryId(data.deliveryId());String identity="ingest:"+data.deliveryId();
   for(int retry=0;retry<4;retry++){
    Pipeline p=resolve(data.repositoryOwner(),data.repositoryName(),data.workflowName(),data.workflowName(),raw,null,token,audit);
    audit.setPipelineId(p.getId());audit.setRepositoryFullName(p.getRepositoryOwner()+"/"+p.getRepositoryName());audit.setSignatureValid(true);
    if(deliveries.existsByDeliveryId(identity))return duplicate(audit,started);
    PipelineStatus status=directStatus(data.status());
    var event=new NormalizedRunEvent(data.externalRunId(),status,clean(data.status(),40),null,clean(data.branch(),200),
     clean(data.commitSha(),64),clean(data.commitMessage(),2000),clean(data.triggeredBy(),100),safeUrl(data.runUrl()),
     data.startedAt(),data.completedAt(),data.updatedAt(),clean(data.failureReason(),2000),data.attempt()==null?1:data.attempt(),payload(raw));
    validate(event);audit.setDeliveryId(identity);
    try{
     var out=ingestion.ingest(p,event,audit,started);metrics.valid();return new WebhookDtos.Result(true,false,out.changed(),out.runId());
    }catch(DuplicateKeyException e){if(deliveries.existsByDeliveryId(identity))return duplicate(audit,started);if(retry==3)throw new FlowSyncException(ErrorCode.RESOURCE_CONFLICT);}
    catch(TransientDataAccessException|TransactionException e){if(retry==3)throw new FlowSyncException(ErrorCode.SERVICE_UNAVAILABLE);}
    catch(FlowSyncException e){if(e.errorCode()!=ErrorCode.RESOURCE_CONFLICT||retry==3)throw e;}
   }
   throw new FlowSyncException(ErrorCode.SERVICE_UNAVAILABLE);
  }catch(FlowSyncException e){reject(audit,e.errorCode(),started);throw e;}
 }
 private Pipeline resolve(String owner,String repo,String path,String name,byte[] raw,String signature,String token,WebhookEvent audit){
  if(owner==null||repo==null||owner.length()>100||repo.length()>100)throw malformed();
  List<Pipeline> candidates=pipelines.findByRepositoryOwnerAndRepositoryName(owner.toLowerCase(Locale.ROOT),repo.toLowerCase(Locale.ROOT));
  List<Pipeline> exact=candidates.stream().filter(p->path!=null&&path.equals(p.getWorkflowName())).toList();
  if(exact.isEmpty())exact=candidates.stream().filter(p->Objects.equals(p.getWorkflowName(),name)
    ||path!=null&&path.substring(path.lastIndexOf('/')+1).equals(p.getWorkflowName())).toList();
  if(exact.isEmpty())throw new FlowSyncException(ErrorCode.PIPELINE_NOT_REGISTERED);
  if(exact.size()==1){audit.setPipelineId(exact.getFirst().getId());audit.setRepositoryFullName(owner.toLowerCase(Locale.ROOT)+"/"+repo.toLowerCase(Locale.ROOT));}
  List<Pipeline> authenticated=exact.stream().filter(p->token==null?signatures.verify(raw,crypto.decrypt(p.getWebhookSecretEncrypted()),signature):
    crypto.constantTimeHashEquals(p.getIngestTokenHash(),crypto.sha256(token))).toList();
  if(authenticated.isEmpty())throw new FlowSyncException(token==null?ErrorCode.WEBHOOK_SIGNATURE_INVALID:ErrorCode.INGEST_TOKEN_INVALID);
  if(authenticated.size()!=1)throw new FlowSyncException(ErrorCode.PIPELINE_AMBIGUOUS);
  return authenticated.getFirst();
 }
 private void headers(String event,String signature,String deliveryId){
  if(event==null||!event.matches("[A-Za-z_]{1,80}")||signature==null||!signature.matches("sha256=[a-fA-F0-9]{64}")
   ||deliveryId==null||!deliveryId.matches("[A-Za-z0-9_-]{1,128}"))throw malformed();
 }
 private void validate(NormalizedRunEvent e){
  if(e.attempt()<1||e.attempt()>100000||e.completedAt()!=null&&e.startedAt()!=null&&e.completedAt().isBefore(e.startedAt()))throw malformed();
 }
 private PipelineStatus directStatus(String value){
  return switch(value.toLowerCase(Locale.ROOT)){
   case "success"->PipelineStatus.SUCCESS;case "failure","failed"->PipelineStatus.FAILED;
   case "cancelled"->PipelineStatus.CANCELLED;case "skipped","neutral"->PipelineStatus.SKIPPED;
   case "in_progress"->PipelineStatus.IN_PROGRESS;case "queued","pending","waiting","requested"->PipelineStatus.QUEUED;
   case "unknown"->PipelineStatus.UNKNOWN;default->throw malformed();
  };
 }
 private <T>T read(byte[] raw,Class<T> type){try{T value=mapper.readValue(raw,type);if(value==null)throw malformed();return value;}catch(java.io.IOException e){throw malformed();}}
 private org.bson.Document payload(byte[] raw){
  try{return redactor.document(mapper.readValue(raw,new TypeReference<Map<String,Object>>(){}));}
  catch(java.io.IOException e){throw malformed();}
 }
 private String clean(String value,int length){return redactor.text(value,length);}
 private String safeUrl(String value){return value!=null&&value.startsWith("https://")?clean(value,1000):null;}
 private WebhookEvent attempt(String type,String delivery){
  WebhookEvent e=new WebhookEvent();e.setDeliveryId("attempt:"+UUID.randomUUID());e.setSuppliedDeliveryId(clean(delivery,128));
  e.setEventType(clean(type,80));e.setReceivedAt(clock.instant());return e;
 }
 private WebhookDtos.Result duplicate(WebhookEvent e,long start){
  e.setDuplicate(true);e.setProcessed(false);e.setFailureReason("duplicate_delivery");metrics.duplicate();
  saveAttempt(e,200,start);return new WebhookDtos.Result(false,true,false,null);
 }
 private void reject(WebhookEvent e,ErrorCode code,long start){
  metrics.rejected();e.setErrorCode(code);e.setFailureReason(code.name());saveAttempt(e,code.status().value(),start);
 }
 private void saveAttempt(WebhookEvent e,int status,long start){
  e.setId(null);e.setVersion(null);e.setDeliveryId("attempt:"+UUID.randomUUID());e.setHttpStatus(status);
  e.setProcessingDurationMs((System.nanoTime()-start)/1000000);deliveries.insert(e);
 }
 private FlowSyncException malformed(){return new FlowSyncException(ErrorCode.WEBHOOK_MALFORMED);}
}
