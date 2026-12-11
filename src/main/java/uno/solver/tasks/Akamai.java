package uno.solver.tasks;

/**
 * Akamai Bot Manager.
 *
 * @see <a href="https://solver.uno/en/captcha/akamai">https://solver.uno/en/captcha/akamai</a>
 */
public final class Akamai extends BaseTask<Akamai> {
    public static final String TYPE = "akamai";

    public Akamai(String websiteUrl, String proxy, String userAgent) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("proxy", proxy);
        require("userAgent", userAgent);
    }

    public Akamai scriptUrl(String scriptUrl) {
        return set("scriptUrl", scriptUrl);
    }

    public Akamai cookies(String cookies) {
        return set("cookies", cookies);
    }

    public Akamai version(String version) {
        return set("version", version);
    }

    public Akamai acceptLanguage(String acceptLanguage) {
        return set("acceptLanguage", acceptLanguage);
    }
}
