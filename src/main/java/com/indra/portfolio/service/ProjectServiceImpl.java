package com.indra.portfolio.service;

import com.indra.portfolio.dto.ProjectRequestDTO;
import com.indra.portfolio.exception.ResourceNotFoundException;
import com.indra.portfolio.model.Project;
import com.indra.portfolio.repository.ProjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public Project createProject(ProjectRequestDTO dto) {
        Project project = mapToEntity(dto);
        project.setCreatedAt(LocalDateTime.now());
        return projectRepository.save(project);
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public List<Project> getFeaturedProjects() {
        return projectRepository.findByFeaturedTrue();
    }

    @Override
    public Project getProjectById(String id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    @Override
    public Project updateProject(String id, ProjectRequestDTO dto) {
        Project existing = getProjectById(id);
        existing.setTitle(dto.getTitle());
        existing.setDescription(dto.getDescription());
        existing.setTechStack(dto.getTechStack());
        existing.setGithubUrl(dto.getGithubUrl());
        existing.setLiveUrl(dto.getLiveUrl());
        existing.setImageUrl(dto.getImageUrl());
        existing.setFeatured(dto.isFeatured());
        return projectRepository.save(existing);
    }

    @Override
    public void deleteProject(String id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }

    private Project mapToEntity(ProjectRequestDTO dto) {
        Project project = new Project();
        project.setTitle(dto.getTitle());
        project.setDescription(dto.getDescription());
        project.setTechStack(dto.getTechStack());
        project.setGithubUrl(dto.getGithubUrl());
        project.setLiveUrl(dto.getLiveUrl());
        project.setImageUrl(dto.getImageUrl());
        project.setFeatured(dto.isFeatured());
        return project;
    }
}
