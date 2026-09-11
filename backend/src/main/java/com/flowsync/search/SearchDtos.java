package com.flowsync.search;
import java.util.List;
public final class SearchDtos{
 private SearchDtos(){}
 public record Hit(String id,String title,String subtitle,String url){}
 public record Results(List<Hit> projects,List<Hit> pipelines,List<Hit> runs,List<Hit> incidents){}
}
