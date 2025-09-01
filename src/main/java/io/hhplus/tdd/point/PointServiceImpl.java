package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@Service
@RequiredArgsConstructor
public class PointServiceImpl implements PointService {

    private final PointHistoryTable pointHistoryTable;
    private final UserPointTable userPointTable;
    private final Map<Long, ReentrantLock> userLocks = new ConcurrentHashMap<>();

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

        // 유저 ID를 기준으로 같은 UserId가 들어오면 Lock이 걸린다.
        // 다른 유저 ID가 요청이 들어오면 Lock이 되지 않는다.
        ReentrantLock lock = userLocks.computeIfAbsent(userId, k -> new ReentrantLock());

        lock.lock();
        try {
            UserPoint userPoint = userPointTable.selectById(userId);
            userPoint.chargePoint(point);

            UserPoint afterUserPoint = userPointTable.insertOrUpdate(userPoint.getId(), userPoint.getPoint());
            pointHistoryTable.insert(userPoint.getId(), point, TransactionType.CHARGE, System.currentTimeMillis());
            return afterUserPoint;
        } finally {
            lock.unlock();
        }

    }

    @Override
    public UserPoint use(long userId, long point) {
        ReentrantLock lock = userLocks.computeIfAbsent(userId, k -> new ReentrantLock());
        lock.lock();

        try {
            UserPoint userPoint = userPointTable.selectById(userId);
            userPoint.usePoint(point);

            UserPoint afterUserPoint = userPointTable.insertOrUpdate(userPoint.getId(), userPoint.getPoint());
            pointHistoryTable.insert(userPoint.getId(), point, TransactionType.USE, System.currentTimeMillis());

            return afterUserPoint;
        } finally {
            lock.unlock();
        }

    }
}
