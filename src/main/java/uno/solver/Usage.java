package uno.solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Usage over an inclusive UTC date range.
 *
 * @param from echo of {@code from}
 * @param to   echo of {@code to}
 * @param days one row per group with activity; never null
 */
public record Usage(String from, String to, List<UsageRow> days) {
    public Usage {
        days = days == null ? List.of() : Collections.unmodifiableList(new ArrayList<>(days));
    }
}
