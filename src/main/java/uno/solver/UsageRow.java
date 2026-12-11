package uno.solver;

/**
 * One usage group.
 *
 * @param date           UTC day; absent with {@code groupBy=type} or {@code key}
 * @param type           captcha type; absent with {@code groupBy=day} or {@code key}
 * @param keyId          API key id; only with {@code groupBy=key}
 * @param solved         tasks that became ready
 * @param failed         failed tasks (not charged)
 * @param costMilliCents charge, counted on the task's creation day
 * @param costUsd        the same amount as decimal USD text
 */
public record UsageRow(String date, String type, String keyId, int solved, int failed, long costMilliCents,
                       String costUsd) {
}
