package uno.solver.tasks;

/**
 * Imperva (Incapsula).
 *
 * @see <a href="https://solver.uno/en/captcha/imperva">https://solver.uno/en/captcha/imperva</a>
 */
public final class Imperva extends BaseTask<Imperva> {
    public static final String TYPE = "imperva";

    public Imperva(String websiteUrl, String scriptUrl, String cookies, String proxy) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("scriptUrl", scriptUrl);
        require("cookies", cookies);
        require("proxy", proxy);
    }

    public Imperva reese84Endpoint(String reese84Endpoint) {
        return set("reese84Endpoint", reese84Endpoint);
    }

    public Imperva userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
