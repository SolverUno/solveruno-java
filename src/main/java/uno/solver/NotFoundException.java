package uno.solver;

/** HTTP 404: the task does not exist ({@code TASK_NOT_FOUND}). */
public class NotFoundException extends ApiException {
    private static final long serialVersionUID = 1L;

    NotFoundException(Data d) {
        super(d);
    }
}
