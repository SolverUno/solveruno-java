package uno.solver;

/** Base class of every exception thrown by the SDK. Unchecked. */
public class SolverUnoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SolverUnoException(String message) {
        super(message);
    }

    public SolverUnoException(String message, Throwable cause) {
        super(message, cause);
    }
}
