package cl.vicente.tasks.exception;

import java.time.Instant;
import java.util.List;

/** Single error format used by the entire API. */
public record ErrorResponse(Instant timestamp, int status, String error, String message, List<String> details) {

    public static ErrorResponse of(int status, String error, String message, List<String> details) {
        return new ErrorResponse(Instant.now(), status, error, message, details);
    }
}
