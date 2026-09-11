package com.flowsync.run;
import com.flowsync.common.BaseDocument;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
@Getter @Setter @Document("pipeline_run_logs")
public class PipelineRunLog extends BaseDocument {
    private String pipelineRunId;
    private String projectId;
    private String pipelineId;
    private Level logLevel=Level.INFO;
    private String message;
    private org.bson.Document rawPayload;
    private PipelineStatus status;
    private String effectId;
    public enum Level { INFO,WARN,ERROR }
}
