package com.flowsync.run;
import java.time.Instant;
public final class AnalyticsDtos{
 private AnalyticsDtos(){}
 public enum Band{EXCELLENT,HEALTHY,WARNING,CRITICAL,INSUFFICIENT_DATA}
 public record Streak(int currentFailureStreak,int longestFailureStreak,Instant lastSuccessAt,String lastSuccessRunId,Instant lastFailureAt,String lastFailureRunId){}
 public record Regression(boolean available,Double baselineSeconds,Double currentSeconds,Double regressionRatio,Double regressionPct,boolean regressed,int baselineSamples,int currentSamples){}
 public record Health(Integer score,Band band,int sampleSize,Double successRate,Double recentRate,Double durationFactor,Integer streakPenalty){}
 public record Analytics(Health health,Streak streak,Regression duration,Double successRate,long completedRuns){}
 public record Comparison(String pipelineId,String pipelineName,Analytics analytics){}
 public record Recovery(long downtimeSeconds,int failedRunCount){}
}
