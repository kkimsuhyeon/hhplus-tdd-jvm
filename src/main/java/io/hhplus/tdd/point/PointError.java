package io.hhplus.tdd.point;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum PointError {

    NOT_ENOUGH_POINT(HttpStatus.BAD_REQUEST, "NOT_ENOUGH_POINT", "포인트 부족"),
    NEGATIVE_POINT(HttpStatus.BAD_REQUEST, "NEGATIVE_POINT", "음수 포인트"),
    ;

    private final HttpStatus status;
    private final String code;
    private final String message;
}
