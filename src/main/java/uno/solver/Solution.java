package uno.solver;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The solution of a ready task. Its fields depend on the captcha type, and a sandbox key returns only
 * {@code token} for every type, so the raw JSON object is kept and the accessors return null when a field is absent.
 */
public final class Solution {
    private final JsonObject raw;

    Solution(JsonObject raw) {
        this.raw = raw;
    }

    /** Token types; every type in the sandbox. */
    public String token() {
        return string("token");
    }

    /** User-Agent to reuse with the same proxy. */
    public String userAgent() {
        return string("userAgent");
    }

    /** GeeTest v3. */
    public String challenge() {
        return string("challenge");
    }

    /** GeeTest v3. */
    public String validate() {
        return string("validate");
    }

    /** GeeTest v3. */
    public String seccode() {
        return string("seccode");
    }

    /** GeeTest v4 ({@code captcha_id}). */
    public String captchaId() {
        return string("captcha_id");
    }

    /** GeeTest v4 ({@code lot_number}). */
    public String lotNumber() {
        return string("lot_number");
    }

    /** GeeTest v4 ({@code pass_token}). */
    public String passToken() {
        return string("pass_token");
    }

    /** GeeTest v4 ({@code gen_time}). */
    public String genTime() {
        return string("gen_time");
    }

    /** GeeTest v4 ({@code captcha_output}). */
    public String captchaOutput() {
        return string("captcha_output");
    }

    /** DataDome ({@code datadome} cookie value) and AWS WAF ({@code aws-waf-token}). */
    public String cookie() {
        return string("cookie");
    }

    /** Cookie name to value: Cloudflare challenge, Akamai, Imperva, Kasada. Empty when absent. */
    public Map<String, String> cookies() {
        return stringMap("cookies");
    }

    /** Header name to value: Kasada. Empty when absent. */
    public Map<String, String> headers() {
        return stringMap("headers");
    }

    /** Image to text. */
    public String text() {
        return string("text");
    }

    /** A copy of the whole solution object as received. */
    public JsonObject raw() {
        return raw.deepCopy();
    }

    private String string(String name) {
        JsonElement e = raw.get(name);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isString() ? e.getAsString() : null;
    }

    private Map<String, String> stringMap(String name) {
        JsonElement e = raw.get(name);
        if (e == null || !e.isJsonObject()) {
            return Map.of();
        }
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : e.getAsJsonObject().entrySet()) {
            JsonElement v = entry.getValue();
            if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isString()) {
                out.put(entry.getKey(), v.getAsString());
            }
        }
        return Collections.unmodifiableMap(out);
    }

    @Override
    public String toString() {
        return raw.toString();
    }
}
