package uno.solver;

/** HTTP 403: {@code IP_NOT_ALLOWED}, {@code SCOPE_MISSING} or {@code TYPE_DISABLED}. */
public class PermissionDeniedException extends ApiException {
    private static final long serialVersionUID = 1L;

    PermissionDeniedException(Data d) {
        super(d);
    }
}
