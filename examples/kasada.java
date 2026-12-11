// solver.uno: kasada example.
// Build the SDK once, then run this file from the repository root with the Java source launcher:
//   mvn -q compile
//   mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime
//   java -cp "target/classes:$(cat target/classpath.txt)" examples/kasada.java
// (on Windows use ; instead of : between the two classpath entries.)
// This type is shown as "soon": until it opens, the API answers TYPE_DISABLED (403).
import uno.solver.SolverUnoClient;
import uno.solver.Task;
import uno.solver.tasks.Kasada;

class KasadaExample {
    static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36";

    public static void main(String[] args) {
        String key = System.getenv("SOLVER_UNO_KEY");
        if (key == null || key.isBlank()) {
            System.err.println("Set SOLVER_UNO_KEY first (a free uno_test_ sandbox key works).");
            System.exit(1);
        }
        SolverUnoClient client = SolverUnoClient.builder().apiKey(key).build();
        Task task = client.solve(new Kasada("https://example.com/login", "http://user:pass@203.0.113.10:8080", USER_AGENT));
        // The fields depend on the type; a sandbox key returns only a placeholder token.
        System.out.println(task.solution().raw());
    }
}
