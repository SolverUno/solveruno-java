package uno.solver;

/** HTTP 402: the balance is empty ({@code BALANCE_INSUFFICIENT}) or the key budget is spent ({@code BUDGET_EXCEEDED}). */
public class InsufficientFundsException extends ApiException {
    private static final long serialVersionUID = 1L;

    InsufficientFundsException(Data d) {
        super(d);
    }
}
