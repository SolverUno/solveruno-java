package uno.solver.tasks;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import uno.solver.TaskRequest;

/**
 * Common base of the captcha type builders. Parameters keep their wire names and the order they were set;
 * unset optionals are never sent.
 *
 * @param <T> the concrete builder, so fluent setters return it
 */
public abstract class BaseTask<T extends BaseTask<T>> implements TaskRequest {
    private final String type;
    private final Map<String, Object> params = new LinkedHashMap<>();

    protected BaseTask(String type) {
        this.type = type;
    }

    @Override
    public final String type() {
        return type;
    }

    @Override
    public final Map<String, Object> params() {
        return Collections.unmodifiableMap(params);
    }

    /** HTTPS URL registered as a webhook endpoint in the panel; the finished task is also posted there. */
    public final T callbackUrl(String callbackUrl) {
        return set("callbackUrl", callbackUrl);
    }

    protected final void require(String wireName, Object value) {
        params.put(wireName, Objects.requireNonNull(value, wireName + " is required"));
    }

    @SuppressWarnings("unchecked")
    protected final T set(String wireName, Object value) {
        if (value == null) {
            params.remove(wireName);
        } else {
            params.put(wireName, value);
        }
        return (T) this;
    }

    protected static Map<String, Object> copy(Map<String, ?> map) {
        return map == null ? null : new LinkedHashMap<>(map);
    }
}
