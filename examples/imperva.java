// solver.uno: imperva example.
// Build the SDK once, then run this file from the repository root with the Java source launcher:
//   mvn -q compile
//   mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime
//   java -cp "target/classes:$(cat target/classpath.txt)" examples/imperva.java
// (on Windows use ; instead of : between the two classpath entries.)
// This type is shown as "soon": until it opens, the API answers TYPE_DISABLED (403).
import uno.solver.SolverUnoClient;
import uno.solver.Task;
import uno.solver.tasks.Imperva;

class ImpervaExample {
    public static void main(String[] args) {
        String key = System.getenv("SOLVER_UNO_KEY");
        if (key == null || key.isBlank()) {
            System.err.println("Set SOLVER_UNO_KEY first (a free uno_test_ sandbox key works).");
            System.exit(1);
        }
        SolverUnoClient client = SolverUnoClient.builder().apiKey(key).build();
        Task task = client.solve(new Imperva("https://example.com/login",
                "https://example.com/_Incapsula_Resource?SWJIYLWA=XXXXXXXXXXXXXXXX",
                "visid_incap_XXXXXXX=XXXXXXXX; incap_ses_XXX_XXXXXXX=XXXXXXXX",
                "http://user:pass@203.0.113.10:8080"));
        // The fields depend on the type; a sandbox key returns only a placeholder token.
        System.out.println(task.solution().raw());
    }
}
