package com.flowsync.run;
import com.flowsync.config.FlowSyncProperties;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;
@Component
public class AnalyticsCalculator{
 public AnalyticsDtos.Analytics calculate(List<PipelineRun> input,Instant now,FlowSyncProperties.Analytics p){
  List<PipelineRun> sorted=ordered(input);
  var streak=streak(sorted,p.getStreakWindowSize());var regression=regression(sorted,p);
  List<PipelineRun> window=sorted.stream().filter(r->r.getStatus().analyticsCompleted()&&r.getStartedAt()!=null
   &&!r.getStartedAt().isBefore(now.minus(Duration.ofDays(p.getLookbackDays())))&&!r.getStartedAt().isAfter(now)).limit(p.getWindowSize()).toList();
  Double rate=window.isEmpty()?null:window.stream().filter(r->r.getStatus()==PipelineStatus.SUCCESS).count()/(double)window.size();
  AnalyticsDtos.Health health;
  if(window.size()<p.getMinimumSamples())health=new AnalyticsDtos.Health(null,AnalyticsDtos.Band.INSUFFICIENT_DATA,window.size(),rate,null,null,null);
  else{
   var recent=window.stream().limit(p.getRecentWindowSize()).toList();
   double recentRate=recent.stream().filter(r->r.getStatus()==PipelineStatus.SUCCESS).count()/(double)recent.size();
   double ratio=regression.available()?regression.regressionRatio():1.0;
   int factorIndex=0;while(factorIndex<p.getDurationRatioCutoffs().size()&&ratio>p.getDurationRatioCutoffs().get(factorIndex))factorIndex++;
   double factor=p.getDurationFactors().get(factorIndex);
   int penalty=Math.min(streak.currentFailureStreak(),p.getMaximumPenalizedStreak())*p.getStreakPenalty();
   int score=(int)Math.round(Math.clamp(rate*p.getSuccessWeight()+recentRate*p.getRecentWeight()+factor*p.getDurationWeight()-penalty,0,100));
   health=new AnalyticsDtos.Health(score,band(score,p),window.size(),rate,recentRate,factor,penalty);
  }
  return new AnalyticsDtos.Analytics(health,streak,regression,rate,window.size());
 }
 public AnalyticsDtos.Streak streak(List<PipelineRun> input,int limit){
  List<PipelineRun> terminal=ordered(input).stream().limit(limit).filter(r->r.getStatus().terminal()).toList();
  int current=0,longest=0,count=0;boolean leading=true;PipelineRun success=null,failure=null;
  for(PipelineRun r:terminal){
   if(r.getStatus()==PipelineStatus.FAILED){count++;if(leading)current++;if(failure==null)failure=r;}
   else{count=0;leading=false;}
   if(r.getStatus()==PipelineStatus.SUCCESS&&success==null)success=r;
   longest=Math.max(longest,count);
  }
  return new AnalyticsDtos.Streak(current,longest,success==null?null:success.getStartedAt(),success==null?null:success.getId(),
   failure==null?null:failure.getStartedAt(),failure==null?null:failure.getId());
 }
 public AnalyticsDtos.Regression regression(List<PipelineRun> input,FlowSyncProperties.Analytics p){
  List<PipelineRun> successes=ordered(input).stream().filter(r->r.getStatus()==PipelineStatus.SUCCESS).toList();
  List<Double> current=successes.stream().limit(p.getCurrentDurationSamples()).map(PipelineRun::getDurationSeconds).filter(Objects::nonNull).filter(v->v>=0).map(Long::doubleValue).toList();
  List<Double> baseline=successes.stream().skip(p.getCurrentDurationSamples()).limit(p.getBaselineWindowSize())
   .map(PipelineRun::getDurationSeconds).filter(Objects::nonNull).filter(v->v>=0).map(Long::doubleValue).toList();
  if(current.size()<p.getCurrentDurationSamples()||baseline.size()<p.getBaselineMinimumSamples())return unavailable(baseline.size(),current.size());
  double old=median(baseline),recent=median(current);
  if(old<=0)return unavailable(baseline.size(),current.size());
  double ratio=recent/old,pct=(ratio-1)*100;
  return new AnalyticsDtos.Regression(true,old,recent,ratio,pct,pct>=p.getRegressionPercent()&&recent-old>=p.getRegressionMinimumDeltaSeconds(),baseline.size(),current.size());
 }
 public Optional<AnalyticsDtos.Recovery> recovery(List<PipelineRun> input,PipelineRun success){
  if(success.getStatus()!=PipelineStatus.SUCCESS||success.getCompletedAt()==null)return Optional.empty();
  List<PipelineRun> ordered=ordered(input);int index=-1;
  for(int i=0;i<ordered.size();i++)if(Objects.equals(ordered.get(i).getId(),success.getId())){index=i;break;}
  if(index<0)return Optional.empty();
  int failed=0;Instant first=null;
  for(PipelineRun r:ordered.subList(index+1,ordered.size())){
   if(!r.getStatus().terminal())continue;
   if(r.getStatus()!=PipelineStatus.FAILED)break;
   failed++;first=r.getStartedAt();
  }
  if(failed==0||first==null||success.getCompletedAt().isBefore(first))return Optional.empty();
  return Optional.of(new AnalyticsDtos.Recovery(Duration.between(first,success.getCompletedAt()).getSeconds(),failed));
 }
 public static double median(List<Double> values){
  List<Double> sorted=values.stream().sorted().toList();if(sorted.isEmpty())throw new IllegalArgumentException("Median requires samples");
  int middle=sorted.size()/2;return sorted.size()%2==1?sorted.get(middle):(sorted.get(middle-1)+sorted.get(middle))/2;
 }
 public static List<PipelineRun> ordered(List<PipelineRun> runs){
  return runs.stream().sorted(Comparator.comparing(PipelineRun::getStartedAt,Comparator.nullsLast(Comparator.reverseOrder()))
   .thenComparing(PipelineRun::getCreatedAt,Comparator.nullsLast(Comparator.reverseOrder()))).toList();
 }
 private AnalyticsDtos.Regression unavailable(int baseline,int current){return new AnalyticsDtos.Regression(false,null,null,null,null,false,baseline,current);}
 private AnalyticsDtos.Band band(int score,FlowSyncProperties.Analytics p){
  if(score>=p.getExcellentMinimum())return AnalyticsDtos.Band.EXCELLENT;if(score>=p.getHealthyMinimum())return AnalyticsDtos.Band.HEALTHY;
  return score>=p.getWarningMinimum()?AnalyticsDtos.Band.WARNING:AnalyticsDtos.Band.CRITICAL;
 }
}
