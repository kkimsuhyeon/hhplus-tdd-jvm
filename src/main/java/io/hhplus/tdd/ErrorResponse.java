package io.hhplus.tdd;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.hhplus.tdd.point.PointError;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ErrorResponse extends RuntimeException {

    @JsonIgnore
    private final HttpStatus status;

    private final String code;
    private final String message;

    public ErrorResponse(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
        this.message = message;
    }

    public ErrorResponse(PointError pointError) {
        super(pointError.getMessage());
        this.status = pointError.getStatus();
        this.code = pointError.getCode();
        this.message = pointError.getMessage();
    }
}
