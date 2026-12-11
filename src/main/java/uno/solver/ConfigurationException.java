package uno.solver;

/**
 * Invalid client configuration or argument (missing key, bad base URL, bad {@code wait}, bad idempotency key,
 * bad verdict). Thrown before any request is sent.
 */
public class ConfigurationException extends SolverUnoException {
    private static final long serialVersionUID = 1L;

    public ConfigurationException(String message) {
        super(message);
    }
}
