package uno.solver;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A captcha type slug plus its parameters, as sent to {@code POST /v1/solve}. The builders in
 * {@code uno.solver.tasks} implement it; {@link #raw(String, Map)} covers anything else.
 */
public interface TaskRequest {
    /** The 16 captcha type slugs, in catalogue order. */
    List<String> TASK_TYPES = List.of(
            "recaptcha-v2", "recaptcha-v3", "recaptcha-mobile", "hcaptcha", "turnstile", "geetest-v3",
            "geetest-v4", "funcaptcha", "datadome", "cloudflare-challenge", "aws-waf", "mtcaptcha", "akamai",
            "imperva", "kasada", "image-to-text");

    /** The type slug, for example {@code turnstile}. */
    String type();

    /** Parameters keyed by their wire names, in the order they are sent. */
    Map<String, Object> params();

    /**
     * A request from a type slug and a parameter map with wire names. Unknown types are left to the server.
     *
     * @throws ConfigurationException when the type is empty
     */
    static TaskRequest raw(String type, Map<String, ?> params) {
        if (type == null || type.isBlank()) {
            throw new ConfigurationException("The task type must not be empty");
        }
        Map<String, Object> copy = Collections.unmodifiableMap(
                params == null ? new LinkedHashMap<>() : new LinkedHashMap<>(params));
        return new TaskRequest() {
            @Override
            public String type() {
                return type;
            }

            @Override
            public Map<String, Object> params() {
                return copy;
            }
        };
    }
}
