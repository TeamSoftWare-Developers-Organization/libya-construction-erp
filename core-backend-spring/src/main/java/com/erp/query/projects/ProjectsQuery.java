package com.erp.query.projects;

import com.erp.core.cqrs.Query;
import com.erp.domain.projects.Project;

import java.util.List;

public record ProjectsQuery() implements Query<List<Project>> {
}
