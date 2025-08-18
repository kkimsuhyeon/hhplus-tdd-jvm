package io.hhplus.tdd.point;

import java.util.List;

public interface PointService {

    UserPoint getUserPoint(long userId);

    List<PointHistory> getUserPointHistory(long userId);

    UserPoint charge(long userId, long point);

    UserPoint use(long userId, long point);
}
