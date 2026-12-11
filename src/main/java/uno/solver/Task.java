package uno.solver;

import java.time.Instant;

/**
 * A captcha task.
 *
 * @param id             task UUID
 * @param type           captcha type slug
 * @param status         {@code queued}, {@code solving}, {@code ready} or {@code failed}
 * @param solution       present when ready
 * @param error          present when failed
 * @param createdAt      creation time
 * @param finishedAt     when the task became ready or failed
 * @param costMilliCents charge in milli-cents (1 USD = 100000); null until ready, for failed tasks and sandbox keys
 * @param costUsd        the same amount as decimal USD text
 */
public record Task(String id, String type, String status, Solution solution, ErrorDetail error, Instant createdAt,
                   Instant finishedAt, Long costMilliCents, String costUsd) {

    /** True when {@code status} is {@code ready}. */
    public boolean isReady() {
        return "ready".equals(status);
    }

    /** True when {@code status} is {@code failed}. */
    public boolean isFailed() {
        return "failed".equals(status);
    }
}
