package io.hhplus.tdd.point;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

@SpringBootTest
class PointServiceConcurrencyTest {

    @Autowired
    private PointService pointService;

    @Test
    void 동시에_포인트_충전() {
        long userId = 1L;
        long chargeAmount = 100L;
        int repeatCount = 10;

        ExecutorService executor = Executors.newFixedThreadPool(5);

        CompletableFuture[] futures = IntStream.range(0, repeatCount)
                .mapToObj(i -> CompletableFuture.runAsync(() -> pointService.charge(userId, chargeAmount)))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).join();

        executor.shutdown();

        UserPoint actual = pointService.getUserPoint(userId);

        Assertions.assertThat(actual.getPoint()).isEqualTo(repeatCount * chargeAmount);
    }

    @Test
    void 동시에_포인트_사용() {
        long userId = 1L;
        long initialPoint = 1000L;
        long usePoint = 50L;
        int repeatCount = 10;

        ExecutorService executor = Executors.newFixedThreadPool(5);

        pointService.charge(userId, initialPoint);

        CompletableFuture[] futures = IntStream.range(0, repeatCount)
                .mapToObj(i -> CompletableFuture.runAsync(() -> pointService.use(userId, usePoint)))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).join();
        executor.shutdown();

        UserPoint actual = pointService.getUserPoint(userId);

        Assertions.assertThat(actual.getPoint()).isEqualTo(initialPoint - (repeatCount * usePoint));
    }

    @Test
    void 동시에_포인트_사용시_포인트부족() {
        long userId = 1L;
        long initialPoint = 500L;
        long usePoint = 100L;
        int repeatCount = 10;

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        ExecutorService executor = Executors.newFixedThreadPool(5);

        pointService.charge(userId, initialPoint);

        CompletableFuture[] futures = IntStream.range(0, repeatCount)
                .mapToObj(i -> CompletableFuture.runAsync(() -> {
                    try {
                        pointService.use(userId, usePoint);
                        successCount.incrementAndGet();
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    }
                }))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(futures).join();
        executor.shutdown();

        UserPoint actual = pointService.getUserPoint(userId);

        Assertions.assertThat(successCount.get()).isLessThanOrEqualTo(5);
        Assertions.assertThat(failCount.get()).isGreaterThan(0);
        Assertions.assertThat(actual.getPoint()).isZero();
    }
}
