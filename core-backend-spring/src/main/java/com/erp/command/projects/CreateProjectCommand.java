package com.erp.command.projects;

import com.erp.core.cqrs.Command;
import com.erp.domain.projects.Project;

import java.math.BigDecimal;

public record CreateProjectCommand(
        String code,
        String name,
        String clientName,
        BigDecimal contractValueLyd
) implements Command<Project> {
}
