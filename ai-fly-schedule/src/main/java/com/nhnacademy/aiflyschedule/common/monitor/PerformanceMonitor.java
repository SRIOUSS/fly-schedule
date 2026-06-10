package com.nhnacademy.aiflyschedule.common.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class PerformanceMonitor {

    private final Map<String, AtomicInteger> callCounts = new ConcurrentHashMap<>();  // toolName, 호출 횟수
    private final Map<String, AtomicLong> totalDurations = new ConcurrentHashMap<>(); // toolName, 총 실행 시간 합계
    private final Map<String, AtomicLong> minDurations = new ConcurrentHashMap<>();   // toolName, 가장 빠른 실행 시간
    private final Map<String, AtomicLong> maxDurations = new ConcurrentHashMap<>();   // toolName, 가장 느린 실행 시간

    public void recordToolCall(String toolName, long duration) {
        callCounts.computeIfAbsent(toolName, k -> new AtomicInteger(0)).incrementAndGet();
        totalDurations.computeIfAbsent(toolName, k -> new AtomicLong(0)).addAndGet(duration);
        minDurations.computeIfAbsent(toolName, k -> new AtomicLong(Long.MAX_VALUE))
                .updateAndGet(current -> Math.min(current, duration));
        maxDurations.computeIfAbsent(toolName, k -> new AtomicLong(0))
                .updateAndGet(current -> Math.max(current, duration));
    }

    public int getCallCount(String toolName) {
        return callCounts.getOrDefault(toolName, new AtomicInteger(0)).get();
    }

    public long getTotalDuration(String toolName) {
        return totalDurations.getOrDefault(toolName, new AtomicLong(0)).get();
    }

    public long getMinDuration(String toolName) {
        return minDurations.getOrDefault(toolName, new AtomicLong(0)).get();
    }

    public long getMaxDuration(String toolName) {
        return maxDurations.getOrDefault(toolName, new AtomicLong(0)).get();
    }
}
