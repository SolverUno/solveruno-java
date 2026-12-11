package uno.solver.tasks;

/**
 * reCAPTCHA v3 (score based, optionally Enterprise).
 *
 * @see <a href="https://solver.uno/en/captcha/recaptcha-v3">https://solver.uno/en/captcha/recaptcha-v3</a>
 */
public final class RecaptchaV3 extends BaseTask<RecaptchaV3> {
    public static final String TYPE = "recaptcha-v3";

    public RecaptchaV3(String websiteUrl, String websiteKey, String pageAction) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("websiteKey", websiteKey);
        require("pageAction", pageAction);
    }

    public RecaptchaV3 minScore(double minScore) {
        return set("minScore", minScore);
    }

    public RecaptchaV3 isEnterprise(boolean isEnterprise) {
        return set("isEnterprise", isEnterprise);
    }

    public RecaptchaV3 apiDomain(String apiDomain) {
        return set("apiDomain", apiDomain);
    }

    public RecaptchaV3 cookies(String cookies) {
        return set("cookies", cookies);
    }

    public RecaptchaV3 proxy(String proxy) {
        return set("proxy", proxy);
    }

    public RecaptchaV3 userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
