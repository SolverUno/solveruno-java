// solver.uno: geetest-v3 example.
// Build the SDK once, then run this file from the repository root with the Java source launcher:
//   mvn -q compile
//   mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime
//   java -cp "target/classes:$(cat target/classpath.txt)" examples/geetest-v3.java
// (on Windows use ; instead of : between the two classpath entries.)
import uno.solver.SolverUnoClient;
import uno.solver.Task;
import uno.solver.tasks.GeetestV3;

class GeetestV3Example {
    public static void main(String[] args) {
        String key = System.getenv("SOLVER_UNO_KEY");
        if (key == null || key.isBlank()) {
            System.err.println("Set SOLVER_UNO_KEY first (a free uno_test_ sandbox key works).");
            System.exit(1);
        }
        SolverUnoClient client = SolverUnoClient.builder().apiKey(key).build();
        Task task = client.solve(new GeetestV3("https://example.com/login", "022397c99c9f646f6477822485f30404",
                "a66f31a53a4ab5e4b0e5e7e5b8d1e4c2"));
        // The fields depend on the type; a sandbox key returns only a placeholder token.
        System.out.println(task.solution().raw());
    }
}
