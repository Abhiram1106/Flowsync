package com.flowsync.project;

import com.flowsync.common.BaseDocument;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter @Setter
@Document("projects")
public class Project extends BaseDocument {
    private String ownerId;
    private String name;
    private String description;
    private String slug;
    private String repositoryUrl;
    private boolean isActive = true;
}
