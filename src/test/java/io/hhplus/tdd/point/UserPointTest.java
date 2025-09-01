package io.hhplus.tdd.point;

import io.hhplus.tdd.ErrorResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

class UserPointTest {

    @Test
    void 포인트_사용시_정상적으로_작동된다() {
        long userId = 1L;
        long enablePoint = 100L;
        long usePoint = 100L;

        UserPoint userPoint = new UserPoint(userId, enablePoint, System.currentTimeMillis());
        userPoint.usePoint(usePoint);

        Assertions.assertThat(userPoint.getPoint()).isEqualTo(enablePoint - usePoint);
    }

    @Test
    void usePointTest_사용_포인트가_기존_포인트보다_많은경우() {
        long userId = 1L;
        long enablePoint = 100L;
        long usePoint = 1000L;

        UserPoint userPoint = new UserPoint(userId, enablePoint, System.currentTimeMillis());

        Assertions.assertThatThrownBy(() -> userPoint.usePoint(usePoint))
                .isInstanceOf(ErrorResponse.class);
    }

    @Test
    void 음수_포인트_전달되는_경우_에러발생() {
        long userId = 1L;
        long enablePoint = 100L;
        long usePoint = -100L;

        UserPoint userPoint = new UserPoint(userId, enablePoint, System.currentTimeMillis());

        Assertions.assertThatThrownBy(() -> userPoint.usePoint(usePoint));
    }

    @Test
    void chargePointTest_정상작동() {
        long userId = 1L;
        long enablePoint = 100L;
        long chargePoint = 100L;

        UserPoint userPoint = new UserPoint(userId, enablePoint, System.currentTimeMillis());
        userPoint.chargePoint(chargePoint);

        Assertions.assertThat(userPoint.getPoint()).isEqualTo(enablePoint + chargePoint);
    }
}