package uno.solver;

import java.util.List;

/**
 * A public plan. Nullable fields are boxed.
 *
 * @param kind            {@code payg}, {@code subscription}, {@code unlimited} or {@code pack}
 * @param period          {@code hourly}, {@code daily}, {@code weekly}, {@code monthly}, {@code yearly},
 *                        {@code lifetime} or null
 * @param solvesPerMinute unlimited plans only
 * @param threadLimit     concurrent tasks; null means no plan limit
 * @param includedSolves  pack tokens; 0 otherwise
 * @param allowedTypes    null means all types
 */
public record Plan(String id, String name, String kind, String period, long priceMilliCents, String priceUsd,
                   int discountPct, long finalPriceMilliCents, String finalPriceUsd, Integer solvesPerMinute,
                   Integer threadLimit, Integer rpsLimit, Integer dailySolveLimit, int includedSolves,
                   List<String> allowedTypes, int priority) {
}
