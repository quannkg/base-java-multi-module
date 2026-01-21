package com.example.basesecurity.context;

import org.slf4j.MDC;

public final class TraceIdHolder {

    private static final String TRACE_ID_KEY = "traceId";

    private TraceIdHolder() {
    }

    public static void setTraceId(String traceId) {
        MDC.put(TRACE_ID_KEY, traceId);
    }

    public static String getTraceId() {
        return MDC.get(TRACE_ID_KEY);
    }

    public static void clear() {
        MDC.remove(TRACE_ID_KEY);
    }
}

