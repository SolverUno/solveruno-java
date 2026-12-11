package uno.solver.tasks;

import java.util.Map;

/**
 * hCaptcha (optionally Enterprise).
 *
 * @see <a href="https://solver.uno/en/captcha/hcaptcha">https://solver.uno/en/captcha/hcaptcha</a>
 */
public final class Hcaptcha extends BaseTask<Hcaptcha> {
    public static final String TYPE = "hcaptcha";

    public Hcaptcha(String websiteUrl, String websiteKey) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("websiteKey", websiteKey);
    }

    public Hcaptcha isInvisible(boolean isInvisible) {
        return set("isInvisible", isInvisible);
    }

    public Hcaptcha isEnterprise(boolean isEnterprise) {
        return set("isEnterprise", isEnterprise);
    }

    public Hcaptcha enterprisePayload(Map<String, ?> enterprisePayload) {
        return set("enterprisePayload", copy(enterprisePayload));
    }

    public Hcaptcha proxy(String proxy) {
        return set("proxy", proxy);
    }

    public Hcaptcha userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
