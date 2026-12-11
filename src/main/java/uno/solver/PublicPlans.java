package uno.solver;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The public plan list. {@code plans} is never null. */
public record PublicPlans(List<Plan> plans, Instant generatedAt) {
    public PublicPlans {
        plans = plans == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(plans));
    }
}
