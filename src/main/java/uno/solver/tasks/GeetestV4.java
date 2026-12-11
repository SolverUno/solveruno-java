package uno.solver.tasks;

/**
 * GeeTest v4.
 *
 * @see <a href="https://solver.uno/en/captcha/geetest-v4">https://solver.uno/en/captcha/geetest-v4</a>
 */
public final class GeetestV4 extends BaseTask<GeetestV4> {
    public static final String TYPE = "geetest-v4";

    public GeetestV4(String websiteUrl, String captchaId) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("captchaId", captchaId);
    }

    public GeetestV4 proxy(String proxy) {
        return set("proxy", proxy);
    }

    public GeetestV4 userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
