package com.indra.portfolio.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "projects")
public class Project {

    @Id
    private String id;

    private String title;

    private String description;

    private List<String> techStack;

    private String githubUrl;

    private String liveUrl;

    private String imageUrl;

    private boolean featured = false;

    private LocalDateTime createdAt = LocalDateTime.now();
}
