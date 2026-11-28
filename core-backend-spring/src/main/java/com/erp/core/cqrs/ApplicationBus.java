package com.erp.core.cqrs;

import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Unified CQS mediator routing commands and queries to their single registered handler.
 */
@Component
public class ApplicationBus {

    private final ApplicationContext context;
    private final Map<Class<?>, CommandHandler<?, ?>> commandHandlers = new ConcurrentHashMap<>();
    private final Map<Class<?>, QueryHandler<?, ?>> queryHandlers = new ConcurrentHashMap<>();

    public ApplicationBus(ApplicationContext context) {
        this.context = context;
    }

    @SuppressWarnings("unchecked")
    public <R, C extends Command<R>> R executeCommand(C command) {
        CommandHandler<C, R> handler = (CommandHandler<C, R>) commandHandlers.computeIfAbsent(
                command.getClass(),
                cmdClass -> resolveHandler(CommandHandler.class, cmdClass)
        );
        return handler.handle(command);
    }

    @SuppressWarnings("unchecked")
    public <R, Q extends Query<R>> R executeQuery(Q query) {
        QueryHandler<Q, R> handler = (QueryHandler<Q, R>) queryHandlers.computeIfAbsent(
                query.getClass(),
                qryClass -> resolveHandler(QueryHandler.class, qryClass)
        );
        return handler.handle(query);
    }

    private <T> T resolveHandler(Class<T> handlerInterface, Class<?> messageClass) {
        Map<String, T> beans = context.getBeansOfType(handlerInterface);
        T matched = null;
        for (T candidate : beans.values()) {
            Class<?> targetClass = AopUtils.getTargetClass(candidate);
            Class<?> handledType = ResolvableType.forClass(handlerInterface, targetClass)
                    .getGeneric(0)
                    .resolve();
            if (messageClass.equals(handledType)) {
                if (matched != null) {
                    throw new IllegalStateException("Multiple handlers registered for " + messageClass.getName());
                }
                matched = candidate;
            }
        }
        if (matched == null) {
            throw new IllegalStateException("No handler registered for " + messageClass.getName());
        }
        return matched;
    }
}
