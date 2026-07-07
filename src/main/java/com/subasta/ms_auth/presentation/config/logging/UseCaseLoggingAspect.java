package com.subasta.ms_auth.presentation.config.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class UseCaseLoggingAspect extends BaseLoggingAspect {
    private static final String EVENT_USECASE_START = "USECASE_START";
    private static final String EVENT_USECASE_END = "USECASE_END";

    public UseCaseLoggingAspect(ObjectMapper objectMapper) {
        super(objectMapper);
    }

    @Override
    protected String getEventStart() {
        return EVENT_USECASE_START;
    }

    @Override
    protected String getEventEnd() {
        return EVENT_USECASE_END;
    }

    @Override
    @Around("@within(com.subasta.ms_auth.shared.annotations.UseCase)")
    public Object profile(ProceedingJoinPoint joinPoint) throws Throwable {
        return super.profile(joinPoint);
    }
}