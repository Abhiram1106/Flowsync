package com.flowsync.unit;
import com.flowsync.run.*;import com.flowsync.support.TestFixtures;
import java.time.*;import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AnalyticsCalculatorTest{
 private final Instant now=Instant.parse("2026-05-27T12:00:00Z");
 private final AnalyticsCalculator calculator=new AnalyticsCalculator();
 private List<PipelineRun> history(int size){List<PipelineRun> list=new ArrayList<>();for(int i=0;i<size;i++)list.add(TestFixtures.run(PipelineStatus.SUCCESS,60,now.minusSeconds((i+1)*3600)));return list;}
 @Test void insufficientAndPerfect(){
  assertNull(calculator.calculate(history(4),now,TestFixtures.properties().getAnalytics()).health().score());
  var result=calculator.calculate(history(20),now,TestFixtures.properties().getAnalytics());
  assertEquals(100,result.health().score());assertEquals(AnalyticsDtos.Band.EXCELLENT,result.health().band());
 }
 @Test void everyBandAndStreakPenalty(){
  var healthy=history(20);for(int i=5;i<10;i++)healthy.get(i).setStatus(PipelineStatus.FAILED);
  assertEquals(AnalyticsDtos.Band.HEALTHY,calculator.calculate(healthy,now,TestFixtures.properties().getAnalytics()).health().band());
  var warning=history(20);for(int i=5;i<15;i++)warning.get(i).setStatus(PipelineStatus.FAILED);
  assertEquals(AnalyticsDtos.Band.WARNING,calculator.calculate(warning,now,TestFixtures.properties().getAnalytics()).health().band());
  var failed=history(20);failed.forEach(r->r.setStatus(PipelineStatus.FAILED));
  assertEquals(0,calculator.calculate(failed,now,TestFixtures.properties().getAnalytics()).health().score());
  assertEquals(AnalyticsDtos.Band.CRITICAL,calculator.calculate(failed,now,TestFixtures.properties().getAnalytics()).health().band());
 }
 @Test void failureStreakCases(){
  assertEquals(0,calculator.streak(List.of(),200).currentFailureStreak());
  assertEquals(0,calculator.streak(history(10),200).longestFailureStreak());
  var list=history(10);list.forEach(r->r.setStatus(PipelineStatus.FAILED));assertEquals(10,calculator.streak(list,200).currentFailureStreak());
  for(int i=1;i<10;i+=2)list.get(i).setStatus(PipelineStatus.SUCCESS);
  assertEquals(1,calculator.streak(list,200).currentFailureStreak());assertEquals(1,calculator.streak(list,200).longestFailureStreak());
 }
 @Test void regressionSampleAndAbsoluteFloors(){
  var list=history(23);for(int i=0;i<3;i++)list.get(i).setDurationSeconds(150L);
  var result=calculator.regression(list,TestFixtures.properties().getAnalytics());assertTrue(result.regressed());assertEquals(150.0,result.regressionPct(),0.001);
  list.forEach(r->r.setDurationSeconds(2L));for(int i=0;i<3;i++)list.get(i).setDurationSeconds(4L);
  assertFalse(calculator.regression(list,TestFixtures.properties().getAnalytics()).regressed());
  assertFalse(calculator.regression(history(7),TestFixtures.properties().getAnalytics()).available());
  assertFalse(calculator.regression(history(23),TestFixtures.properties().getAnalytics()).regressed());
 }
 @Test void recoveryUsesActualTimestamps(){
  var list=history(4);for(int i=1;i<4;i++)list.get(i).setStatus(PipelineStatus.FAILED);
  var recovery=calculator.recovery(list,list.getFirst()).orElseThrow();assertEquals(3,recovery.failedRunCount());assertEquals(10860,recovery.downtimeSeconds());
 }
 @Test void cancelledBreaksFailureStreak(){
  var list=history(3);list.get(0).setStatus(PipelineStatus.FAILED);list.get(1).setStatus(PipelineStatus.CANCELLED);list.get(2).setStatus(PipelineStatus.FAILED);
  assertEquals(1,calculator.streak(list,200).currentFailureStreak());
 }
}
