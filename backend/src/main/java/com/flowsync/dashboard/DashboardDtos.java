package com.flowsync.dashboard;
import com.flowsync.pipeline.Pipeline.Environment;
import com.flowsync.run.*;
import com.flowsync.incident.IncidentDtos;
import com.flowsync.project.ProjectDtos;
import java.time.*;
import java.util.*;
public final class DashboardDtos{
 private DashboardDtos(){}
 public record Summary(long totalProjects,long totalPipelines,long successfulRuns,long failedRuns,long runningPipelines,
  long queuedRuns,long openIncidents,Double healthScore,List<RunDtos.View> recentRuns,List<IncidentDtos.View> recentIncidents,List<Activity> recentActivity){}
 public record EnvironmentSummary(Environment environment,long projects,long pipelines,long successfulRuns,long failedRuns,
  long runningPipelines,long openIncidents,Double healthScore){}
 public record FailureBucket(LocalDate date,long success,long failed){}
 public record Activity(String type,String icon,String severity,String title,String description,Instant timestamp,Map<String,String> links){}
 public record ProjectSummary(ProjectDtos.View project,Double healthScore,List<RunDtos.View> recentRuns,List<IncidentDtos.View> incidents,List<Activity> activity){}
}
