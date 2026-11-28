package com.erp.query.projects;

import com.erp.core.cqrs.QueryHandler;
import com.erp.domain.projects.Project;
import com.erp.infrastructure.persistence.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProjectByIdHandler implements QueryHandler<ProjectByIdQuery, Optional<Project>> {

    private final ProjectRepository projectRepository;

    public ProjectByIdHandler(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Project> handle(ProjectByIdQuery query) {
        return projectRepository.findById(query.id());
    }
}
