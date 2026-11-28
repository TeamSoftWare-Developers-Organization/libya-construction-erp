package com.erp.graphql;

import com.erp.command.projects.CreateProjectCommand;
import com.erp.core.cqrs.ApplicationBus;
import com.erp.domain.projects.Project;
import com.erp.query.projects.ProjectByIdQuery;
import com.erp.query.projects.ProjectsQuery;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Controller
public class ProjectGraphQlController {

    private final ApplicationBus bus;

    public ProjectGraphQlController(ApplicationBus bus) {
        this.bus = bus;
    }

    @QueryMapping
    public String health() {
        return "OK";
    }

    @QueryMapping
    public List<Project> projects() {
        return bus.executeQuery(new ProjectsQuery());
    }

    @QueryMapping
    public Project project(@Argument UUID id) {
        return bus.executeQuery(new ProjectByIdQuery(id)).orElse(null);
    }

    @MutationMapping
    public Project createProject(@Argument CreateProjectInput input) {
        return bus.executeCommand(new CreateProjectCommand(
                input.code(),
                input.name(),
                input.clientName(),
                input.contractValueLyd()
        ));
    }

    public record CreateProjectInput(
            String code,
            String name,
            String clientName,
            BigDecimal contractValueLyd
    ) {
    }
}
