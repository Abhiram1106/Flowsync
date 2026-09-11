package com.flowsync.unit;
import com.flowsync.webhook.GitHubStatusMapper;
import com.flowsync.run.PipelineStatus;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GitHubStatusMapperTest{
 @ParameterizedTest @CsvSource({"queued,,QUEUED","requested,,QUEUED","waiting,,QUEUED","pending,,QUEUED","in_progress,,IN_PROGRESS",
 "completed,success,SUCCESS","completed,failure,FAILED","completed,timed_out,FAILED","completed,startup_failure,FAILED",
 "completed,action_required,FAILED","completed,cancelled,CANCELLED","completed,skipped,SKIPPED","completed,neutral,SKIPPED",
 "completed,,UNKNOWN","completed,unexpected,UNKNOWN","unexpected,success,UNKNOWN"})
 void everyMapping(String status,String conclusion,PipelineStatus expected){assertEquals(expected,GitHubStatusMapper.map(status,conclusion));}
 @Test void nullStatus(){assertEquals(PipelineStatus.UNKNOWN,GitHubStatusMapper.map(null,null));}
}
