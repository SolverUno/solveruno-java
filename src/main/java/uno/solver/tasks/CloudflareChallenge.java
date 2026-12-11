package uno.solver.tasks;

/**
 * Cloudflare challenge pages (WAF, interstitial, Under Attack Mode, JS challenge).
 *
 * @see <a href="https://solver.uno/en/captcha/cloudflare-challenge">https://solver.uno/en/captcha/cloudflare-challenge</a>
 */
public final class CloudflareChallenge extends BaseTask<CloudflareChallenge> {
    public static final String TYPE = "cloudflare-challenge";

    public CloudflareChallenge(String websiteUrl, String proxy, String userAgent) {
        super(TYPE);
        require("websiteURL", websiteUrl);
        require("proxy", proxy);
        require("userAgent", userAgent);
    }

    public CloudflareChallenge variant(String variant) {
        return set("variant", variant);
    }

    public CloudflareChallenge html(String html) {
        return set("html", html);
    }

    public CloudflareChallenge mode(String mode) {
        return set("mode", mode);
    }

    public CloudflareChallenge websiteKey(String websiteKey) {
        return set("websiteKey", websiteKey);
    }

    public CloudflareChallenge pageAction(String pageAction) {
        return set("pageAction", pageAction);
    }

    public CloudflareChallenge data(String data) {
        return set("data", data);
    }

    public CloudflareChallenge pageData(String pageData) {
        return set("pageData", pageData);
    }
}
