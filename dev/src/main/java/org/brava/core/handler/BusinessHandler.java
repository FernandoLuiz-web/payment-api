package org.brava.core.handler;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ValidationException;
import jakarta.validation.Validator;
import org.jboss.logging.Logger;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Base class for all application handlers following CQRS/Vertical Slice pattern.
 * Provides automatic validation, logging, and transaction management.
 *
 * @param <TRequest> The request type
 * @param <TResponse> The response type
 */
public abstract class BusinessHandler<TRequest, TResponse> {

    private static final Logger LOG = Logger.getLogger(BusinessHandler.class);

    @Inject
    Validator validator;

    /**
     * Executes the business operation with the given request
     */
    @Transactional
    public TResponse execute(TRequest request) {
        if (request != null && shouldValidate()) {
            validateRequest(request);
        }

        if (shouldLogRequest() && request != null) {
            LOG.debugf("Executing handler %s with request: %s",
                    this.getClass().getSimpleName(), request);
        }

        TResponse response = handle(request);

        if (shouldLogResponse() && response != null) {
            LOG.debugf("%s response: %s",
                    this.getClass().getSimpleName(), response);
        }

        return response;
    }

    /**
     * Executes the business operation without a request (for operations without parameters)
     */
    @Transactional
    public TResponse execute() {
        return execute(null);
    }

    /**
     * Core business logic to be implemented by subclasses
     */
    protected abstract TResponse handle(TRequest request);

    /**
     * Validates the request using Bean Validation
     */
    private void validateRequest(TRequest request) {
        if (validator == null) {
            LOG.warn("Validator not available - skipping validation");
            return;
        }

        Set<ConstraintViolation<TRequest>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));

            LOG.warnf("Validation failed for %s: %s",
                    this.getClass().getSimpleName(), errors);

            throw new ValidationException("Validation failed: " + errors);
        }
    }

    /**
     * Whether to validate the request. Default: true
     */
    protected boolean shouldValidate() {
        return true;
    }

    /**
     * Whether to log the request. Default: true in debug mode
     */
    protected boolean shouldLogRequest() {
        return LOG.isDebugEnabled();
    }

    /**
     * Whether to log the response. Default: true in debug mode
     */
    protected boolean shouldLogResponse() {
        return LOG.isDebugEnabled();
    }
}
