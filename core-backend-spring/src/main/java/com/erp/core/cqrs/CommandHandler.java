package com.erp.core.cqrs;

/**
 * Handles a single {@link Command} type.
 */
public interface CommandHandler<C extends Command<R>, R> {
    R handle(C command);
}
