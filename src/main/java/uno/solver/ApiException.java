package uno.solver;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.net.http.HttpHeaders;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/** The API answered with a non-2xx status. Subclasses tell the status classes apart. */
public class ApiException extends SolverUnoException {
    private static final long serialVersionUID = 1L;

    private final int status;
    private final String code;
    private final String errorMessage;
    private final String requestId;
    private final String docs;
    private final transient List<FieldError> fields;
    private final Integer retryAfter;
    private final String body;
    private final String idempotencyKey;

    ApiException(Data d) {
        super(format(d.status, d.code, d.message, d.requestId));
        this.status = d.status;
        this.code = d.code;
        this.errorMessage = d.message;
        this.requestId = d.requestId;
        this.docs = d.docs;
        this.fields = d.fields;
        this.retryAfter = d.retryAfter;
        this.body = d.body;
        this.idempotencyKey = d.idempotencyKey;
    }

    /** HTTP status code. */
    public int status() {
        return status;
    }

    /** Error code from the envelope, or null when the body carried none (for example a proxy error page). */
    public String code() {
        return code;
    }

    /** The human readable message from the envelope, or null. */
    public String errorMessage() {
        return errorMessage;
    }

    /** Request id from the body, else the {@code X-Request-Id} header, or null. */
    public String requestId() {
        return requestId;
    }

    /** Documentation link for the code, or null. */
    public String docs() {
        return docs;
    }

    /** Invalid fields reported with {@code VALIDATION_FAILED}; empty otherwise. */
    public List<FieldError> fields() {
        return fields == null ? List.of() : fields;
    }

    /** The {@code Retry-After} header in seconds, when present. */
    public OptionalInt retryAfter() {
        return retryAfter == null ? OptionalInt.empty() : OptionalInt.of(retryAfter);
    }

    /** The raw response body. */
    public String body() {
        return body;
    }

    /** The idempotency key of the {@code solve} call that failed; null for other methods. */
    public String idempotencyKey() {
        return idempotencyKey;
    }

    static String format(int status, String code, String message, String requestId) {
        StringBuilder sb = new StringBuilder().append(status);
        if (code != null) {
            sb.append(' ').append(code);
        }
        if (message != null) {
            sb.append(code != null ? ": " : " ").append(message);
        }
        if (requestId != null) {
            sb.append(" (request ").append(requestId).append(')');
        }
        return sb.toString();
    }

    static ApiException from(int status, String body, HttpHeaders headers, String idempotencyKey) {
        ErrorDetail detail = null;
        try {
            JsonElement root = JsonParser.parseString(body == null ? "" : body);
            if (root.isJsonObject()) {
                JsonElement error = root.getAsJsonObject().get("error");
                if (error != null && error.isJsonObject()) {
                    detail = Json.GSON.fromJson(error, ErrorDetail.class);
                }
            }
        } catch (RuntimeException notJson) {
            // keep the raw body only
        }
        String requestId = detail != null && detail.requestId() != null
                ? detail.requestId()
                : headers.firstValue("X-Request-Id").orElse(null);
        Data d = new Data(status,
                detail == null ? null : detail.code(),
                detail == null ? null : detail.message(),
                requestId,
                detail == null ? null : detail.docs(),
                detail == null ? List.of() : detail.fields(),
                parseRetryAfter(headers.firstValue("Retry-After")),
                body,
                idempotencyKey);
        switch (status) {
            case 400:
                return new ValidationException(d);
            case 401:
                return new AuthenticationException(d);
            case 402:
                return new InsufficientFundsException(d);
            case 403:
                return new PermissionDeniedException(d);
            case 404:
                return new NotFoundException(d);
            case 429:
                return new RateLimitException(d);
            default:
                return status >= 500 && status <= 599 ? new ServerException(d) : new ApiException(d);
        }
    }

    /** Integer seconds only; an HTTP-date or anything else counts as absent. */
    static Integer parseRetryAfter(Optional<String> value) {
        if (value.isEmpty()) {
            return null;
        }
        String v = value.get().trim();
        if (v.isEmpty() || v.length() > 9 || !v.chars().allMatch(c -> c >= '0' && c <= '9')) {
            return null;
        }
        return Integer.parseInt(v);
    }

    static final class Data {
        final int status;
        final String code;
        final String message;
        final String requestId;
        final String docs;
        final List<FieldError> fields;
        final Integer retryAfter;
        final String body;
        final String idempotencyKey;

        Data(int status, String code, String message, String requestId, String docs, List<FieldError> fields,
             Integer retryAfter, String body, String idempotencyKey) {
            this.status = status;
            this.code = code;
            this.message = message;
            this.requestId = requestId;
            this.docs = docs;
            this.fields = fields;
            this.retryAfter = retryAfter;
            this.body = body;
            this.idempotencyKey = idempotencyKey;
        }
    }
}
