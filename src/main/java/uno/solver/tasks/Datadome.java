package uno.solver.tasks;

/**
 * DataDome. The proxy and User-Agent must be the ones that will reuse the cookie.
 *
 * @see <a href="https://solver.uno/en/captcha/datadome">https://solver.uno/en/captcha/datadome</a>
 */
public final class Datadome extends BaseTask<Datadome> {
    public static final String TYPE = "datadome";

    public Datadome(String websiteUrl, String captchaUrl, String proxy, String userAgent) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("captchaUrl", captchaUrl);
        require("proxy", proxy);
        require("userAgent", userAgent);
    }
}
