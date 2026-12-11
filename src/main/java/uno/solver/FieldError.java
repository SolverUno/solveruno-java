package uno.solver;

/** One invalid request field, reported with {@code VALIDATION_FAILED}. */
public record FieldError(String field, String message) {
}
