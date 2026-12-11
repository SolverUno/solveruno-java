package uno.solver.tasks;

import java.util.Map;

/**
 * reCAPTCHA v2 (checkbox or invisible, optionally Enterprise).
 *
 * @see <a href="https://solver.uno/en/captcha/recaptcha-v2">https://solver.uno/en/captcha/recaptcha-v2</a>
 */
public final class RecaptchaV2 extends BaseTask<RecaptchaV2> {
    public static final String TYPE = "recaptcha-v2";

    public RecaptchaV2(String websiteUrl, String websiteKey) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("websiteKey", websiteKey);
    }

    public RecaptchaV2 isInvisible(boolean isInvisible) {
        return set("isInvisible", isInvisible);
    }

    public RecaptchaV2 isEnterprise(boolean isEnterprise) {
        return set("isEnterprise", isEnterprise);
    }

    public RecaptchaV2 enterprisePayload(Map<String, ?> enterprisePayload) {
        return set("enterprisePayload", copy(enterprisePayload));
    }

    public RecaptchaV2 dataS(String dataS) {
        return set("dataS", dataS);
    }

    public RecaptchaV2 apiDomain(String apiDomain) {
        return set("apiDomain", apiDomain);
    }

    public RecaptchaV2 cookies(String cookies) {
        return set("cookies", cookies);
    }

    public RecaptchaV2 proxy(String proxy) {
        return set("proxy", proxy);
    }

    public RecaptchaV2 userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
