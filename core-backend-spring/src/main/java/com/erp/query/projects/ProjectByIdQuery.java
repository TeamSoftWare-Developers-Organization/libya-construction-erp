package com.erp.query.projects;

import com.erp.core.cqrs.Query;
import com.erp.domain.projects.Project;

import java.util.Optional;
import java.util.UUID;

public record ProjectByIdQuery(UUID id) implements Query<Optional<Project>> {
}
