package com.indra.portfolio.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.indra.portfolio.dto.ProjectRequestDTO;
import com.indra.portfolio.exception.ResourceNotFoundException;
import com.indra.portfolio.model.Project;
import com.indra.portfolio.repository.ProjectRepository;

class ProjectServiceImplTest {

    private ProjectRepository projectRepository;
    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        projectRepository = mock(ProjectRepository.class);
        projectService = new ProjectServiceImpl(projectRepository);
    }

    @Test
    void createProject_shouldMapDtoAndPersistProject() {
        ProjectRequestDTO dto = new ProjectRequestDTO();
        dto.setTitle("Portfolio App");
        dto.setDescription("A sample app");
        dto.setTechStack(List.of("Java", "Spring"));
        dto.setGithubUrl("https://github.com/example");
        dto.setLiveUrl("https://example.com");
        dto.setImageUrl("https://example.com/image.png");
        dto.setFeatured(true);

        Project savedProject = new Project();
        savedProject.setId("project-1");
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        Project result = projectService.createProject(dto);

        assertSame(savedProject, result);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void getAllProjects_shouldReturnAllProjects() {
        List<Project> projects = List.of(new Project(), new Project());
        when(projectRepository.findAll()).thenReturn(projects);

        List<Project> result = projectService.getAllProjects();

        assertSame(projects, result);
        verify(projectRepository).findAll();
    }

    @Test
    void getFeaturedProjects_shouldReturnFeaturedProjects() {
        List<Project> featured = List.of(new Project());
        when(projectRepository.findByFeaturedTrue()).thenReturn(featured);

        List<Project> result = projectService.getFeaturedProjects();

        assertSame(featured, result);
        verify(projectRepository).findByFeaturedTrue();
    }

    @Test
    void getProjectById_shouldReturnProjectWhenExists() {
        Project project = new Project();
        project.setId("project-1");
        when(projectRepository.findById("project-1")).thenReturn(Optional.of(project));

        Project result = projectService.getProjectById("project-1");

        assertSame(project, result);
    }

    @Test
    void getProjectById_shouldThrowWhenProjectDoesNotExist() {
        when(projectRepository.findById("missing")).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> projectService.getProjectById("missing"));

        assertTrue(exception.getMessage().contains("missing"));
    }

    @Test
    void updateProject_shouldUpdateExistingProjectAndPersist() {
        Project existing = new Project();
        existing.setId("project-1");
        existing.setTitle("Old");
        existing.setDescription("Old desc");
        existing.setTechStack(List.of("Old"));
        existing.setGithubUrl("https://old");
        existing.setLiveUrl("https://live-old");
        existing.setImageUrl("https://img-old");
        existing.setFeatured(false);

        when(projectRepository.findById("project-1")).thenReturn(Optional.of(existing));
        when(projectRepository.save(any(Project.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectRequestDTO dto = new ProjectRequestDTO();
        dto.setTitle("New");
        dto.setDescription("New desc");
        dto.setTechStack(List.of("Java"));
        dto.setGithubUrl("https://new");
        dto.setLiveUrl("https://live-new");
        dto.setImageUrl("https://img-new");
        dto.setFeatured(true);

        Project result = projectService.updateProject("project-1", dto);

        assertSame(existing, result);
        assertEquals("New", existing.getTitle());
        assertEquals("New desc", existing.getDescription());
        assertEquals(List.of("Java"), existing.getTechStack());
        assertTrue(existing.isFeatured());
        verify(projectRepository).save(existing);
    }

    @Test
    void deleteProject_shouldDeleteWhenExists() {
        when(projectRepository.existsById("project-1")).thenReturn(true);

        projectService.deleteProject("project-1");

        verify(projectRepository).deleteById("project-1");
    }

    @Test
    void deleteProject_shouldThrowWhenProjectDoesNotExist() {
        when(projectRepository.existsById("project-1")).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> projectService.deleteProject("project-1"));

        assertTrue(exception.getMessage().contains("project-1"));
        verify(projectRepository, never()).deleteById(anyString());
    }
}
