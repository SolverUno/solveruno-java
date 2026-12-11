package uno.solver.tasks;

/**
 * FunCaptcha (Arkose Labs).
 *
 * @see <a href="https://solver.uno/en/captcha/funcaptcha">https://solver.uno/en/captcha/funcaptcha</a>
 */
public final class Funcaptcha extends BaseTask<Funcaptcha> {
    public static final String TYPE = "funcaptcha";

    public Funcaptcha(String websiteUrl, String websitePublicKey) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("websitePublicKey", websitePublicKey);
    }

    public Funcaptcha funcaptchaApiJsSubdomain(String funcaptchaApiJsSubdomain) {
        return set("funcaptchaApiJSSubdomain", funcaptchaApiJsSubdomain);
    }

    public Funcaptcha data(String data) {
        return set("data", data);
    }

    public Funcaptcha proxy(String proxy) {
        return set("proxy", proxy);
    }

    public Funcaptcha userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
