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

    public void printStatistics() {
        log.info("==================== Tool 성능 통계 ====================");
        callCounts.forEach((toolName, count) -> {
            long total = totalDurations.get(toolName).get();
            long min = minDurations.get(toolName).get();
            long max = maxDurations.get(toolName).get();
            double avg = (double) total / count.get();

            log.info("Tool: {}", toolName);
            log.info("  호출 횟수: {}", count.get());
            log.info("  총 실행 시간: {}ms ({}초)", total, total / 1000.0);
            log.info("  평균 실행 시간: {}ms", String.format("%.2f", avg));
            log.info("  최소 실행 시간: {}ms", min);
            log.info("  최대 실행 시간: {}ms", max);
            log.info("--------------------------------------------------");
        });
        log.info("======================================================");
    }

    public void reset() {
        callCounts.clear();
        totalDurations.clear();
        minDurations.clear();
        maxDurations.clear();
        log.info("성능 통계가 초기화 됨");
    }

}
