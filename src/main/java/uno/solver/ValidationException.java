package uno.solver;

/** HTTP 400: a parameter is missing or invalid ({@code VALIDATION_FAILED}); {@link #fields()} says which. */
public class ValidationException extends ApiException {
    private static final long serialVersionUID = 1L;

    ValidationException(Data d) {
        super(d);
    }
}
