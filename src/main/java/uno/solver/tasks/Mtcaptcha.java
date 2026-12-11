package uno.solver.tasks;

/**
 * MTCaptcha.
 *
 * @see <a href="https://solver.uno/en/captcha/mtcaptcha">https://solver.uno/en/captcha/mtcaptcha</a>
 */
public final class Mtcaptcha extends BaseTask<Mtcaptcha> {
    public static final String TYPE = "mtcaptcha";

    public Mtcaptcha(String websiteUrl, String websiteKey) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("websiteKey", websiteKey);
    }

    public Mtcaptcha proxy(String proxy) {
        return set("proxy", proxy);
    }

    public Mtcaptcha userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
