package uno.solver;

/** DNS, connect, TLS, reset or timeout: no HTTP answer was received. */
public class NetworkException extends SolverUnoException {
    private static final long serialVersionUID = 1L;

    private final boolean timeout;
    private final String idempotencyKey;

    NetworkException(String message, Throwable cause, boolean timeout, String idempotencyKey) {
        super(message, cause);
        this.timeout = timeout;
        this.idempotencyKey = idempotencyKey;
    }

    /** True when the attempt ran out of time. */
    public boolean isTimeout() {
        return timeout;
    }

    /** The idempotency key of the {@code solve} call that failed; null for other methods. */
    public String idempotencyKey() {
        return idempotencyKey;
    }
}
