package io.hhplus.tdd.point;

import io.hhplus.tdd.ErrorResponse;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserPoint {
    private long id;
    private long point;
    private long updateMillis;

    public static UserPoint empty(long id) {
        return new UserPoint(id, 0, System.currentTimeMillis());
    }

    public void usePoint(long point) {

        if (point < 0) {
            throw new ErrorResponse(PointError.NEGATIVE_POINT);
        }

        if (this.point < point) {
            throw new ErrorResponse(PointError.NOT_ENOUGH_POINT);
        }

        this.point = this.point - point;
    }

    public void chargePoint(long point) {
        this.point = this.point + point;
    }
}
