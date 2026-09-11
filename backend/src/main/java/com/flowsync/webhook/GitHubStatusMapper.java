package com.flowsync.webhook;
import com.flowsync.run.PipelineStatus;
import com.flowsync.common.Redactor;
import java.util.Locale;
import org.slf4j.Logger;import org.slf4j.LoggerFactory;
public final class GitHubStatusMapper{
 private static final Logger LOG=LoggerFactory.getLogger(GitHubStatusMapper.class);
 private static final Redactor REDACTOR=new Redactor();
 private GitHubStatusMapper(){}
 public static PipelineStatus map(String status,String conclusion){
  String s=status==null?"":status.toLowerCase(Locale.ROOT),c=conclusion==null?"":conclusion.toLowerCase(Locale.ROOT);
  PipelineStatus result=switch(s){
   case "queued","requested","waiting","pending"->PipelineStatus.QUEUED;
   case "in_progress"->PipelineStatus.IN_PROGRESS;
   case "completed"->switch(c){
    case "success"->PipelineStatus.SUCCESS;
    case "failure","timed_out","startup_failure","action_required"->PipelineStatus.FAILED;
    case "cancelled"->PipelineStatus.CANCELLED;
    case "skipped","neutral"->PipelineStatus.SKIPPED;
    default->PipelineStatus.UNKNOWN;
   };
   default->PipelineStatus.UNKNOWN;
  };
  if(result==PipelineStatus.UNKNOWN)LOG.warn("Unmapped GitHub status={}, conclusion={}",REDACTOR.text(status,80),REDACTOR.text(conclusion,80));
  return result;
 }
}
