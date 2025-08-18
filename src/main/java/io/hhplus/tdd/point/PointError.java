package io.hhplus.tdd.point;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum PointError {

    NOT_ENOUGH_POINT(HttpStatus.BAD_REQUEST, "NOT_ENOUGH_POINT", "포인트 부족"),
    ;

    private final HttpStatus status;
    private final String code;
    private final String message;
}
