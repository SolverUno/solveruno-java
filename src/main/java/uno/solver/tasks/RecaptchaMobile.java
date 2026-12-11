package uno.solver.tasks;

/**
 * reCAPTCHA in a mobile app (Android or iOS).
 *
 * @see <a href="https://solver.uno/en/captcha/recaptcha-mobile">https://solver.uno/en/captcha/recaptcha-mobile</a>
 */
public final class RecaptchaMobile extends BaseTask<RecaptchaMobile> {
    public static final String TYPE = "recaptcha-mobile";

    public RecaptchaMobile(String appPackageName, String appKey, String appAction) {
        super(TYPE);
        require("appPackageName", appPackageName);
        require("appKey", appKey);
        require("appAction", appAction);
    }

    public RecaptchaMobile appDevice(String appDevice) {
        return set("appDevice", appDevice);
    }

    public RecaptchaMobile proxy(String proxy) {
        return set("proxy", proxy);
    }
}
