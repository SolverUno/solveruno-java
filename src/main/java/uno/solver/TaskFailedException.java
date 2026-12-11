package uno.solver;

/** {@code solve} received a finished task with status {@code failed}. Nothing is charged and nothing is retried. */
public class TaskFailedException extends SolverUnoException {
    private static final long serialVersionUID = 1L;

    private final transient Task task;
    private final String idempotencyKey;

    TaskFailedException(Task task, String idempotencyKey) {
        super(describe(task));
        this.task = task;
        this.idempotencyKey = idempotencyKey;
    }

    /** The failed task, with its {@link Task#error()}. */
    public Task task() {
        return task;
    }

    /** The error code of the task, typically {@code TASK_TIMEOUT} or {@code NO_PROVIDER}. */
    public String code() {
        return task.error() == null ? null : task.error().code();
    }

    /** The human readable message of the task error, or null. */
    public String errorMessage() {
        return task.error() == null ? null : task.error().message();
    }

    /** The idempotency key used by the {@code solve} call. */
    public String idempotencyKey() {
        return idempotencyKey;
    }

    private static String describe(Task task) {
        ErrorDetail e = task.error();
        StringBuilder sb = new StringBuilder("Task ").append(task.id()).append(" failed");
        if (e != null && e.code() != null) {
            sb.append(": ").append(e.code());
            if (e.message() != null) {
                sb.append(": ").append(e.message());
            }
        }
        return sb.toString();
    }
}
