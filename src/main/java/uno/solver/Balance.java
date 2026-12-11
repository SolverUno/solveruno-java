package uno.solver;

/**
 * Account balance.
 *
 * @param balanceMilliCents available balance after open reservations; 1 cent = 1000, 1 USD = 100000
 * @param balanceUsd        the same amount as decimal USD text
 * @param currency          always {@code USD}
 */
public record Balance(long balanceMilliCents, String balanceUsd, String currency) {
}
