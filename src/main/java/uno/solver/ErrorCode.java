package uno.solver;

/** Stable error codes returned by the API. Codes are kept as plain strings, so new codes never break decoding. */
public final class ErrorCode {
    public static final String KEY_INVALID = "KEY_INVALID";
    public static final String KEY_REVOKED = "KEY_REVOKED";
    public static final String KEY_EXPIRED = "KEY_EXPIRED";
    public static final String IP_NOT_ALLOWED = "IP_NOT_ALLOWED";
    public static final String SCOPE_MISSING = "SCOPE_MISSING";
    public static final String RATE_LIMITED = "RATE_LIMITED";
    public static final String DAILY_LIMIT_REACHED = "DAILY_LIMIT_REACHED";
    public static final String BUDGET_EXCEEDED = "BUDGET_EXCEEDED";
    public static final String BALANCE_INSUFFICIENT = "BALANCE_INSUFFICIENT";
    public static final String TYPE_DISABLED = "TYPE_DISABLED";
    public static final String NO_PROVIDER = "NO_PROVIDER";
    public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
    public static final String TASK_NOT_FOUND = "TASK_NOT_FOUND";
    public static final String TASK_TIMEOUT = "TASK_TIMEOUT";
    public static final String MAINTENANCE = "MAINTENANCE";
    public static final String INTERNAL_ERROR = "INTERNAL_ERROR";

    private ErrorCode() {
    }
}
