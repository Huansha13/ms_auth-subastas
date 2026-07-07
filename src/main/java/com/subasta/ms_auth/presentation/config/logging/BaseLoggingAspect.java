package com.subasta.ms_auth.presentation.config.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseLoggingAspect {
    protected static final String K1_EVENT = "event";
    protected static final String K2_METHOD = "method";
    protected static final String K4_INPUT = "input";
    protected static final String K5_RESULT = "result";
    protected static final String K6_DURATION = "duration_ms";
    protected static final String K7_COUNT = "count";
    protected static final int MAX_ITEMS = 10;

    protected final ObjectMapper objectMapper;

    protected String toJson(Map<String, Object> data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            return data.toString();
        }
    }

    protected Object truncateResult(Object obj) {
        if (obj == null) return "NULL";
        if (obj instanceof Collection<?> col) {
            if (col.size() > MAX_ITEMS) {
                ArrayList<Object> list = new ArrayList<>();
                col.stream().limit(MAX_ITEMS).forEach(list::add);
                return list;
            }
            return obj;
        }
        return obj;
    }

    protected Object toJsonArgs(Object[] args) {
        if (args == null || args.length == 0) return "[]";
        for (Object arg : args) {
            if (arg instanceof byte[] byteArray) {
                return "[BYTES:" + byteArray.length + "]";
            }
        }
        return args;
    }

    protected void logStart(Map<String, Object> logMap) {
        log.info(toJson(logMap));
    }

    protected void logEnd(Map<String, Object> logMap) {
        log.info(toJson(logMap));
    }

    protected void logError(Map<String, Object> logMap, Throwable ex) {
        logMap.put(K5_RESULT, "ERROR");
        log.error(toJson(logMap), ex);
    }

    protected Object handleMonoLogging(Mono<?> mono, long start, Map<String, Object> startLogMap, Map<String, Object> endLogMap) {
        return mono
                .doOnSuccess(res -> {
                    endLogMap.put(K5_RESULT, truncateResult(res));
                    endLogMap.put(K6_DURATION, System.currentTimeMillis() - start);
                    logEnd(endLogMap);
                })
                .doOnError(ex -> logError(startLogMap, ex));
    }

    protected Object handleFluxLogging(Flux<?> flux, long start, Map<String, Object> startLogMap, Map<String, Object> endLogMap) {
        return flux
                .collectList()
                .flatMapMany(list -> {
                    endLogMap.put(K5_RESULT, truncateResult(list));
                    endLogMap.put(K6_DURATION, System.currentTimeMillis() - start);
                    if (list instanceof List<?> l) {
                        endLogMap.put(K7_COUNT, l.size());
                    }
                    logEnd(endLogMap);
                    return Flux.fromIterable(list);
                })
                .doOnError(ex -> logError(startLogMap, ex));
    }

    protected Object handleResultLogging(Object result, long start, Map<String, Object> startLogMap, Map<String, Object> endLogMap) {
        if (result instanceof Mono<?> mono) {
            return handleMonoLogging(mono, start, startLogMap, endLogMap);
        }
        if (result instanceof Flux<?> flux) {
            return handleFluxLogging(flux, start, startLogMap, endLogMap);
        }
        return result;
    }

    protected abstract String getEventStart();

    protected abstract String getEventEnd();

    public Object profile(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();

        Map<String, Object> startLogMap = new LinkedHashMap<>();
        startLogMap.put(K1_EVENT, getEventStart());
        startLogMap.put(K2_METHOD, methodName);
        Map<String, Object> inputMap = new LinkedHashMap<>();
        inputMap.put("args", toJsonArgs(joinPoint.getArgs()));
        startLogMap.put(K4_INPUT, inputMap);
        logStart(startLogMap);

        Object result = joinPoint.proceed();

        Map<String, Object> endLogMap = new LinkedHashMap<>();
        endLogMap.put(K1_EVENT, getEventEnd());
        endLogMap.put(K2_METHOD, methodName);

        return handleResultLogging(result, start, startLogMap, endLogMap);
    }
}