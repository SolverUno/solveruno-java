// solver.uno: recaptcha-v3 example.
// Build the SDK once, then run this file from the repository root with the Java source launcher:
//   mvn -q compile
//   mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime
//   java -cp "target/classes:$(cat target/classpath.txt)" examples/recaptcha-v3.java
// (on Windows use ; instead of : between the two classpath entries.)
import uno.solver.SolverUnoClient;
import uno.solver.Task;
import uno.solver.tasks.RecaptchaV3;

class RecaptchaV3Example {
    public static void main(String[] args) {
        String key = System.getenv("SOLVER_UNO_KEY");
        if (key == null || key.isBlank()) {
            System.err.println("Set SOLVER_UNO_KEY first (a free uno_test_ sandbox key works).");
            System.exit(1);
        }
        SolverUnoClient client = SolverUnoClient.builder().apiKey(key).build();
        Task task = client.solve(new RecaptchaV3("https://example.com/login", "6LcXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", "login")
                .minScore(0.7));
        System.out.println(task.solution().token());
    }
}
