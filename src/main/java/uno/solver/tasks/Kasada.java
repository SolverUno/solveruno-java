package uno.solver.tasks;

/**
 * Kasada.
 *
 * @see <a href="https://solver.uno/en/captcha/kasada">https://solver.uno/en/captcha/kasada</a>
 */
public final class Kasada extends BaseTask<Kasada> {
    public static final String TYPE = "kasada";

    public Kasada(String websiteUrl, String proxy, String userAgent) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("proxy", proxy);
        require("userAgent", userAgent);
    }

    public Kasada scriptUrl(String scriptUrl) {
        return set("scriptUrl", scriptUrl);
    }
}
