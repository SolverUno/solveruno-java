package uno.solver;

/** HTTP 401: the key is not valid, revoked or expired ({@code KEY_INVALID}, {@code KEY_REVOKED}, {@code KEY_EXPIRED}). */
public class AuthenticationException extends ApiException {
    private static final long serialVersionUID = 1L;

    AuthenticationException(Data d) {
        super(d);
    }
}
