package uno.solver.tasks;

/**
 * AWS WAF captcha.
 *
 * @see <a href="https://solver.uno/en/captcha/aws-waf">https://solver.uno/en/captcha/aws-waf</a>
 */
public final class AwsWaf extends BaseTask<AwsWaf> {
    public static final String TYPE = "aws-waf";

    public AwsWaf(String websiteUrl, String websiteKey, String iv, String context) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("websiteKey", websiteKey);
        require("iv", iv);
        require("context", context);
    }

    public AwsWaf challengeScript(String challengeScript) {
        return set("challengeScript", challengeScript);
    }

    public AwsWaf captchaScript(String captchaScript) {
        return set("captchaScript", captchaScript);
    }

    public AwsWaf proxy(String proxy) {
        return set("proxy", proxy);
    }
}
