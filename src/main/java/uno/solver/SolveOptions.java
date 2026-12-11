package uno.solver;

import java.util.Optional;
import java.util.OptionalInt;

/** Options of one {@code solve} call. */
public final class SolveOptions {
    static final SolveOptions DEFAULT = new SolveOptions(null, null);

    private final Integer waitSeconds;
    private final String idempotencyKey;

    private SolveOptions(Integer waitSeconds, String idempotencyKey) {
        this.waitSeconds = waitSeconds;
        this.idempotencyKey = idempotencyKey;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** The {@code wait} query parameter, 1..120 seconds; empty means the server default. */
    public OptionalInt waitSeconds() {
        return waitSeconds == null ? OptionalInt.empty() : OptionalInt.of(waitSeconds);
    }

    /** The caller's idempotency key; empty means a random UUID per {@code solve} call. */
    public Optional<String> idempotencyKey() {
        return Optional.ofNullable(idempotencyKey);
    }

    public static final class Builder {
        private Integer waitSeconds;
        private String idempotencyKey;

        private Builder() {
        }

        /** How long the server may hold the request open, 1..120 seconds. */
        public Builder waitSeconds(int seconds) {
            this.waitSeconds = seconds;
            return this;
        }

        /** 1..128 printable ASCII characters. Repeat a key to reattach to the same task within 24 hours. */
        public Builder idempotencyKey(String key) {
            this.idempotencyKey = key;
            return this;
        }

        /** @throws ConfigurationException when a value is out of range */
        public SolveOptions build() {
            if (waitSeconds != null && (waitSeconds < 1 || waitSeconds > 120)) {
                throw new ConfigurationException("wait must be between 1 and 120 seconds");
            }
            if (idempotencyKey != null) {
                if (idempotencyKey.isEmpty() || idempotencyKey.length() > 128
                        || !idempotencyKey.chars().allMatch(c -> c >= 0x20 && c <= 0x7E)) {
                    throw new ConfigurationException("The idempotency key must be 1 to 128 printable ASCII characters");
                }
            }
            return new SolveOptions(waitSeconds, idempotencyKey);
        }
    }
}
