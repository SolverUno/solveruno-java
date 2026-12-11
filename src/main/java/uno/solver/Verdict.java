package uno.solver;

/** Feedback on a solution, sent with {@link SolverUnoClient#reportTask(String, Verdict)}. */
public enum Verdict {
    /** The site accepted the solution. */
    GOOD("good"),
    /** The site rejected the solution. */
    INCORRECT("incorrect");

    private final String wireValue;

    Verdict(String wireValue) {
        this.wireValue = wireValue;
    }

    /** The value sent to the API. */
    public String wireValue() {
        return wireValue;
    }
}
