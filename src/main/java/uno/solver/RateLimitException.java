package uno.solver;

/** HTTP 429: {@code RATE_LIMITED} (retried) or {@code DAILY_LIMIT_REACHED} (not retried). */
public class RateLimitException extends ApiException {
    private static final long serialVersionUID = 1L;

    RateLimitException(Data d) {
        super(d);
    }
}
