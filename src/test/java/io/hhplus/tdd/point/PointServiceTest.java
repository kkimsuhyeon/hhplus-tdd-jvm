package io.hhplus.tdd.point;

import io.hhplus.tdd.ErrorResponse;
import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PointServiceTest {

    @Mock
    private UserPointTable userPointTable;

    @Mock
    private PointHistoryTable pointHistoryTable;

    @InjectMocks
    private PointServiceImpl pointService;

    @Test
    void 유저ID로_포인트_조회() {
        long userId = 1L;
        long point = 1000L;
        UserPoint expected = new UserPoint(userId, point, System.currentTimeMillis());
        when(userPointTable.selectById(userId)).thenReturn(expected);

        UserPoint actual = pointService.getUserPoint(userId);

        verify(userPointTable, times(1)).selectById(userId);

        Assertions.assertThat(actual.getId()).isEqualTo(expected.getId());
        Assertions.assertThat(actual.getPoint()).isEqualTo(expected.getPoint());
    }

    @Test
    void 유저ID로_포인트_내역_조회() {
        long userId = 1L;
        List<PointHistory> expected = new ArrayList<>();
        expected.add(new PointHistory(1L, userId, 100L, TransactionType.CHARGE, System.currentTimeMillis()));
        expected.add(new PointHistory(2L, userId, 50L, TransactionType.USE, System.currentTimeMillis()));
        expected.add(new PointHistory(3L, userId, 100L, TransactionType.CHARGE, System.currentTimeMillis()));
        when(pointHistoryTable.selectAllByUserId(userId)).thenReturn(expected);

        List<PointHistory> actual = pointService.getUserPointHistory(userId);

        verify(pointHistoryTable, times(1)).selectAllByUserId(userId);

        Assertions.assertThat(actual).hasSize(expected.size());
    }

    @Test
    void 유저_포인트_충전() {
        long userId = 1L;
        long point = 1000L;
        long chargePoint = 100L;

        UserPoint beforeUserPoint = new UserPoint(userId, point, System.currentTimeMillis());
        UserPoint afterUserPoint = new UserPoint(userId, point + chargePoint, System.currentTimeMillis());
        PointHistory expectedPointHistory = new PointHistory(1L, userId, chargePoint, TransactionType.CHARGE, System.currentTimeMillis());

        when(userPointTable.selectById(userId)).thenReturn(beforeUserPoint);
        when(userPointTable.insertOrUpdate(userId, point + chargePoint)).thenReturn(afterUserPoint);
        when(pointHistoryTable.insert(eq(userId), eq(chargePoint), eq(TransactionType.CHARGE), any(Long.class))).thenReturn(expectedPointHistory);

        UserPoint actual = pointService.charge(userId, chargePoint);

        verify(userPointTable, times(1)).selectById(userId);
        verify(userPointTable, times(1)).insertOrUpdate(userId, point + chargePoint);
        verify(pointHistoryTable, times(1)).insert(eq(userId), eq(chargePoint), eq(TransactionType.CHARGE), any(Long.class));

        Assertions.assertThat(actual.getId()).isEqualTo(userId);
        Assertions.assertThat(actual.getPoint()).isEqualTo(point + chargePoint);
    }

    @Test
    void 유저_포인트_사용() {
        long userId = 1L;
        long point = 1000L;
        long usePoint = 100L;

        UserPoint userPoint = new UserPoint(userId, point, System.currentTimeMillis());
        UserPoint expectedUserPoint = new UserPoint(userId, point - usePoint, System.currentTimeMillis());
        PointHistory expectedPointHistory = new PointHistory(1L, userId, point, TransactionType.USE, System.currentTimeMillis());

        when(userPointTable.selectById(userId)).thenReturn(userPoint);
        when(userPointTable.insertOrUpdate(userId, point - usePoint)).thenReturn(expectedUserPoint);
        when(pointHistoryTable.insert(eq(userId), eq(usePoint), eq(TransactionType.USE), any(Long.class))).thenReturn(expectedPointHistory);

        UserPoint actual = pointService.use(userId, usePoint);

        verify(userPointTable, times(1)).selectById(userId);
        verify(userPointTable, times(1)).insertOrUpdate(userId, point - usePoint);
        verify(pointHistoryTable, times(1)).insert(eq(userId), eq(usePoint), eq(TransactionType.USE), any(Long.class));

        Assertions.assertThat(actual.getId()).isEqualTo(userId);
        Assertions.assertThat(actual.getPoint()).isEqualTo(point - usePoint);
    }

    @Test
    void 유저_포인트_부족으로_사용실패() {
        long userId = 1L;
        long enablePoint = 100L;
        long usePoint = 1000L;

        UserPoint expectedEnableUserPoint = new UserPoint(userId, enablePoint, System.currentTimeMillis());

        when(userPointTable.selectById(userId)).thenReturn(expectedEnableUserPoint);

        Assertions.assertThatThrownBy(() -> pointService.use(userId, usePoint))
                .isInstanceOf(ErrorResponse.class);

        verify(userPointTable, times(1)).selectById(userId);
        verify(userPointTable, times(0)).insertOrUpdate(userId, usePoint);
        verify(pointHistoryTable, times(0)).insert(eq(userId), eq(usePoint), eq(TransactionType.USE), any(Long.class));
    }


}