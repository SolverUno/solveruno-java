package uno.solver.tasks;

/**
 * GeeTest v3.
 *
 * @see <a href="https://solver.uno/en/captcha/geetest-v3">https://solver.uno/en/captcha/geetest-v3</a>
 */
public final class GeetestV3 extends BaseTask<GeetestV3> {
    public static final String TYPE = "geetest-v3";

    public GeetestV3(String websiteUrl, String gt, String challenge) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("gt", gt);
        require("challenge", challenge);
    }

    public GeetestV3 geetestApiServerSubdomain(String geetestApiServerSubdomain) {
        return set("geetestApiServerSubdomain", geetestApiServerSubdomain);
    }

    public GeetestV3 proxy(String proxy) {
        return set("proxy", proxy);
    }

    public GeetestV3 userAgent(String userAgent) {
        return set("userAgent", userAgent);
    }
}
