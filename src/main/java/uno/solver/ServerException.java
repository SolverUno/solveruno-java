package uno.solver;

/** Any HTTP 5xx: {@code INTERNAL_ERROR}, {@code NO_PROVIDER}, {@code MAINTENANCE}, or a proxy error page. */
public class ServerException extends ApiException {
    private static final long serialVersionUID = 1L;

    ServerException(Data d) {
        super(d);
    }
}
