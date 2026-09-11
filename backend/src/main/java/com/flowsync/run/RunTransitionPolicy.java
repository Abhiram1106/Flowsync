package com.flowsync.run;
import org.springframework.stereotype.Component;
@Component
public class RunTransitionPolicy {
    public boolean accepts(PipelineRun current,NormalizedRunEvent next){
        if(current==null)return true;
        if(next.attempt()<current.getAttempt())return false;
        if(next.attempt()>current.getAttempt())return true;
        if(current.getProviderUpdatedAt()!=null&&next.providerUpdatedAt()!=null
                &&next.providerUpdatedAt().isBefore(current.getProviderUpdatedAt()))return false;
        if(current.getStatus().terminal())return false;
        if(current.getStatus()==PipelineStatus.IN_PROGRESS&&next.status()==PipelineStatus.QUEUED)return false;
        return current.getStatus()!=next.status()
                || next.providerUpdatedAt()!=null&&(current.getProviderUpdatedAt()==null||next.providerUpdatedAt().isAfter(current.getProviderUpdatedAt()));
    }
}
