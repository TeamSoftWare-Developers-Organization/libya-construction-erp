package com.erp.core.cqrs;

/**
 * Handles a single {@link Query} type without side effects.
 */
public interface QueryHandler<Q extends Query<R>, R> {
    R handle(Q query);
}
