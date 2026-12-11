package uno.solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Error object used inside a failed task and in the error envelope.
 *
 * @param code      stable error code, see {@link ErrorCode}
 * @param message   human readable text; never parse it
 * @param docs      link to the documentation of the code
 * @param requestId request id, equal to the {@code X-Request-Id} header
 * @param fields    invalid fields, with {@code VALIDATION_FAILED}; never null
 */
public record ErrorDetail(String code, String message, String docs, String requestId, List<FieldError> fields) {
    public ErrorDetail {
        fields = fields == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(fields));
    }
}
