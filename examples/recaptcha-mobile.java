// solver.uno: recaptcha-mobile example.
// Build the SDK once, then run this file from the repository root with the Java source launcher:
//   mvn -q compile
//   mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime
//   java -cp "target/classes:$(cat target/classpath.txt)" examples/recaptcha-mobile.java
// (on Windows use ; instead of : between the two classpath entries.)
// This type is shown as "soon": until it opens, the API answers TYPE_DISABLED (403).
import uno.solver.SolverUnoClient;
import uno.solver.Task;
import uno.solver.tasks.RecaptchaMobile;

class RecaptchaMobileExample {
    public static void main(String[] args) {
        String key = System.getenv("SOLVER_UNO_KEY");
        if (key == null || key.isBlank()) {
            System.err.println("Set SOLVER_UNO_KEY first (a free uno_test_ sandbox key works).");
            System.exit(1);
        }
        SolverUnoClient client = SolverUnoClient.builder().apiKey(key).build();
        Task task = client.solve(new RecaptchaMobile("com.example.app", "6LcXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", "login")
                .appDevice("android"));
        System.out.println(task.solution().token());
    }
}
