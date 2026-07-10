package com.indra.portfolio.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ProjectRequestDTO {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotEmpty(message = "At least one technology must be listed")
    private List<String> techStack;

    private String githubUrl;

    private String liveUrl;

    private String imageUrl;

    private boolean featured;
}
