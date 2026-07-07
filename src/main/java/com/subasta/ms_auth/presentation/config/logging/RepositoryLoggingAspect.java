package com.subasta.ms_auth.presentation.config.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class RepositoryLoggingAspect extends BaseLoggingAspect {
    private static final String EVENT_REPO_START = "REPO_START";
    private static final String EVENT_REPO_END = "REPO_END";

    public RepositoryLoggingAspect(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected String getEventStart() {
        return EVENT_REPO_START;
    }

    @Override
    protected String getEventEnd() {
        return EVENT_REPO_END;
    }

    @Override
    @Around("within(@org.springframework.stereotype.Repository *)")
    public Object profile(ProceedingJoinPoint joinPoint) throws Throwable {
        return super.profile(joinPoint);
    }
}