package com.erp.command.projects;

import com.erp.core.cqrs.CommandHandler;
import com.erp.domain.projects.Project;
import com.erp.infrastructure.persistence.ProjectRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateProjectHandler implements CommandHandler<CreateProjectCommand, Project> {

    private final ProjectRepository projectRepository;
    private final StringRedisTemplate redisTemplate;

    public CreateProjectHandler(ProjectRepository projectRepository, StringRedisTemplate redisTemplate) {
        this.projectRepository = projectRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @Transactional
    public Project handle(CreateProjectCommand cmd) {
        Project project = new Project(cmd.code(), cmd.name(), cmd.clientName(), cmd.contractValueLyd(), "ACTIVE");
        Project saved = projectRepository.save(project);
        redisTemplate.delete("cache:financial_dashboard");
        return saved;
    }
}
