package uno.solver.tasks;

/**
 * Cloudflare Turnstile.
 *
 * @see <a href="https://solver.uno/en/captcha/turnstile">https://solver.uno/en/captcha/turnstile</a>
 */
public final class Turnstile extends BaseTask<Turnstile> {
    public static final String TYPE = "turnstile";

    public Turnstile(String websiteUrl, String websiteKey) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("websiteKey", websiteKey);
    }

    public Turnstile action(String action) {
        return set("action", action);
    }

    public Turnstile data(String data) {
        return set("data", data);
    }

    public Turnstile pageData(String pageData) {
        return set("pageData", pageData);
    }

    public Turnstile proxy(String proxy) {
        return set("proxy", proxy);
    }

    public Turnstile userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
