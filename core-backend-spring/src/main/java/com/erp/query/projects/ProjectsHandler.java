package com.erp.query.projects;

import com.erp.core.cqrs.QueryHandler;
import com.erp.domain.projects.Project;
import com.erp.infrastructure.persistence.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectsHandler implements QueryHandler<ProjectsQuery, List<Project>> {

    private final ProjectRepository projectRepository;

    public ProjectsHandler(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> handle(ProjectsQuery query) {
        return projectRepository.findAll();
    }
}
