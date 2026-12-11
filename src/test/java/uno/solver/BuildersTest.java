package uno.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import uno.solver.tasks.Akamai;
import uno.solver.tasks.AwsWaf;
import uno.solver.tasks.CloudflareChallenge;
import uno.solver.tasks.Datadome;
import uno.solver.tasks.Funcaptcha;
import uno.solver.tasks.GeetestV3;
import uno.solver.tasks.GeetestV4;
import uno.solver.tasks.Hcaptcha;
import uno.solver.tasks.ImageToText;
import uno.solver.tasks.Imperva;
import uno.solver.tasks.Kasada;
import uno.solver.tasks.Mtcaptcha;
import uno.solver.tasks.RecaptchaMobile;
import uno.solver.tasks.RecaptchaV2;
import uno.solver.tasks.RecaptchaV3;
import uno.solver.tasks.Turnstile;

class BuildersTest {
    private static final String U = "https://example.com/login";

    private static void check(TaskRequest req, String type, String... wireNames) {
        assertEquals(type, req.type());
        assertEquals(List.of(wireNames), List.copyOf(req.params().keySet()), type);
        assertFalse(req.params().containsKey("callbackUrl"), type);
    }

    @Test
    void builders() {
        check(new RecaptchaV2(U, "k"), "recaptcha-v2", "websiteURL", "websiteKey");
        check(new RecaptchaV3(U, "k", "login"), "recaptcha-v3", "websiteURL", "websiteKey", "pageAction");
        check(new RecaptchaMobile("com.example.app", "k", "login"), "recaptcha-mobile",
                "appPackageName", "appKey", "appAction");
        check(new Hcaptcha(U, "k"), "hcaptcha", "websiteURL", "websiteKey");
        check(new Turnstile(U, "k"), "turnstile", "websiteURL", "websiteKey");
        check(new GeetestV3(U, "gt", "ch"), "geetest-v3", "websiteURL", "gt", "challenge");
        check(new GeetestV4(U, "id"), "geetest-v4", "websiteURL", "captchaId");
        check(new Funcaptcha(U, "pk"), "funcaptcha", "websiteURL", "websitePublicKey");
        check(new Datadome(U, "https://example.com/c", "p", "ua"), "datadome",
                "websiteURL", "captchaUrl", "proxy", "userAgent");
        check(new CloudflareChallenge(U, "p", "ua"), "cloudflare-challenge", "websiteURL", "proxy", "userAgent");
        check(new AwsWaf(U, "k", "iv", "ctx"), "aws-waf", "websiteURL", "websiteKey", "iv", "context");
        check(new Mtcaptcha(U, "k"), "mtcaptcha", "websiteURL", "websiteKey");
        check(new Akamai(U, "p", "ua"), "akamai", "websiteURL", "proxy", "userAgent");
        check(new Imperva(U, "https://example.com/s", "a=1", "p"), "imperva",
                "websiteURL", "scriptUrl", "cookies", "proxy");
        check(new Kasada(U, "p", "ua"), "kasada", "websiteURL", "proxy", "userAgent");
        check(new ImageToText("aGk="), "image-to-text", "body");
        assertEquals(16, TaskRequest.TASK_TYPES.size());
    }

    @Test
    void trickyWireNames() {
        assertEquals("s", new RecaptchaV2(U, "k").dataS("s").params().get("dataS"));
        assertEquals("api", new Funcaptcha(U, "pk").funcaptchaApiJsSubdomain("api").params()
                .get("funcaptchaApiJSSubdomain"));
        assertEquals(true, new ImageToText("aGk=").caseSensitive(true).params().get("case"));
        assertEquals("sub", new GeetestV3(U, "gt", "ch").geetestApiServerSubdomain("sub").params()
                .get("geetestApiServerSubdomain"));
        assertEquals("/r", new Imperva(U, "s", "c", "p").reese84Endpoint("/r").params().get("reese84Endpoint"));
        assertEquals("aGk=", ImageToText.fromBytes(new byte[] {'h', 'i'}).params().get("body"));
        assertEquals(Map.of("rqdata", "x"),
                new Hcaptcha(U, "k").enterprisePayload(Map.of("rqdata", "x")).params().get("enterprisePayload"));
    }

    @Test
    void optionalsKeepOrderAndSerialise() {
        RecaptchaV3 req = new RecaptchaV3(U, "k", "login").minScore(0.7).isEnterprise(true)
                .callbackUrl("https://example.com/hook");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", req.type());
        body.putAll(req.params());
        assertEquals("{\"type\":\"recaptcha-v3\",\"websiteURL\":\"https://example.com/login\",\"websiteKey\":\"k\","
                + "\"pageAction\":\"login\",\"minScore\":0.7,\"isEnterprise\":true,"
                + "\"callbackUrl\":\"https://example.com/hook\"}", Json.GSON.toJson(body));
        assertFalse(new Turnstile(U, "k").action("a").action(null).params().containsKey("action"));
        assertThrows(NullPointerException.class, () -> new Turnstile(null, "k"));
        assertEquals("a=1; b=2", Json.GSON.fromJson(Json.GSON.toJson(
                new RecaptchaV2(U, "k").cookies("a=1; b=2").params()), Map.class).get("cookies"));
        assertFalse(Json.GSON.toJson(new RecaptchaV2(U, "k").cookies("a=1").params()).contains("\\u003d"));
    }
}
