package com.indra.portfolio.service;

import com.indra.portfolio.dto.ProjectRequestDTO;
import com.indra.portfolio.model.Project;

import java.util.List;

public interface ProjectService {
    Project createProject(ProjectRequestDTO dto);
    List<Project> getAllProjects();
    List<Project> getFeaturedProjects();
    Project getProjectById(String id);
    Project updateProject(String id, ProjectRequestDTO dto);
    void deleteProject(String id);
}
