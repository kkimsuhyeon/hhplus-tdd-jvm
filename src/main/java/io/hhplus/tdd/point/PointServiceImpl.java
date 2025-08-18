package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {

    private final PointHistoryTable pointHistoryTable;
    private final UserPointTable userPointTable;

    @Override
    public UserPoint getUserPoint(long userId) {
        return userPointTable.selectById(userId);
    }

    @Override
    public List<PointHistory> getUserPointHistory(long userId) {
        return pointHistoryTable.selectAllByUserId(userId);
    }

    @Override
    public UserPoint charge(long userId, long point) {

        UserPoint userPoint = userPointTable.selectById(userId);
        userPoint.chargePoint(point);

        UserPoint afterUserPoint = userPointTable.insertOrUpdate(userPoint.getId(), userPoint.getPoint());
        pointHistoryTable.insert(userPoint.getId(), point, TransactionType.CHARGE, System.currentTimeMillis());

        return afterUserPoint;
    }

    @Override
    public UserPoint use(long userId, long point) {

        UserPoint userPoint = userPointTable.selectById(userId);
        userPoint.usePoint(point);

        UserPoint afterUserPoint = userPointTable.insertOrUpdate(userPoint.getId(), userPoint.getPoint());
        pointHistoryTable.insert(userPoint.getId(), point, TransactionType.USE, System.currentTimeMillis());

        return afterUserPoint;
    }
}
