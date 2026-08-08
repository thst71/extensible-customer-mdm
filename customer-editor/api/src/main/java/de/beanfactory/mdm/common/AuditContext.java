package de.beanfactory.mdm.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * Resolves the acting steward for audit stamping (R-08). In this iteration the actor is
 * simply read from a request header forwarded by the BFF. It is NOT used for authorization.
 */
@Component
public class AuditContext {

    private static final String DEFAULT_ACTOR = "anonymous";

    private final HttpServletRequest request;
    private final String actorHeader;

    public AuditContext(HttpServletRequest request,
                        org.springframework.core.env.Environment env) {
        this.request = request;
        this.actorHeader = env.getProperty("mdm.actor-header", "X-Actor");
    }

    public String actor() {
        String actor = request.getHeader(actorHeader);
        return (actor == null || actor.isBlank()) ? DEFAULT_ACTOR : actor;
    }
}

