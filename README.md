# solver.uno Java SDK

Solve reCAPTCHA, hCaptcha, Turnstile, GeeTest and 12 more captcha types with one request.

[![CI](https://github.com/SolverUno/solveruno-java/actions/workflows/ci.yml/badge.svg)](https://github.com/SolverUno/solveruno-java/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-94DB08.svg)](LICENSE)
[![Java 17+](https://img.shields.io/badge/java-17%2B-94DB08.svg)](#install)

## What is solver.uno

[solver.uno](https://solver.uno) is a captcha solving API. One request solves one captcha: `POST /v1/solve` keeps
the connection open until the task is finished (up to 120 s), so there is no polling. You pay per solved task from a
prepaid balance; failed and timed-out tasks cost nothing, and `uno_test_` sandbox keys are free.

## Install

Requires Java 17 or newer. The only runtime dependency is Gson.

```bash
git clone https://github.com/SolverUno/solveruno-java.git
cd solveruno-java
mvn -q install
```

Then depend on `uno.solver:solveruno:0.1.0`:

```xml
<dependency>
  <groupId>uno.solver</groupId>
  <artifactId>solveruno</artifactId>
  <version>0.1.0</version>
</dependency>
```

With Gradle, add `mavenLocal()` to `repositories` and `implementation("uno.solver:solveruno:0.1.0")`.

A release on Maven Central is planned; until then install from this repository.

## Quick start (sandbox)

```bash
export SOLVER_UNO_KEY=uno_test_...          # PowerShell: $env:SOLVER_UNO_KEY = "uno_test_..."
```

```java
import uno.solver.SolverUnoClient;
import uno.solver.Task;
import uno.solver.tasks.Turnstile;

public class Quickstart {
    public static void main(String[] args) {
        SolverUnoClient client = new SolverUnoClient(); // reads SOLVER_UNO_KEY
        Task task = client.solve(new Turnstile("https://example.com/login", "0x4AAAAAAAXXXXXXXXXXXXXX"));
        System.out.println(task.solution().token());
    }
}
```

A sandbox key is validated like a live key but never reaches a solver: after about a second it returns a `ready` task
whose placeholder `token` starts with `uno_test_`, for every captcha type, and it costs nothing. Switch to a
`uno_live_` key to solve for real; nothing else changes.

The [`examples/`](examples) folder has this quick start and one file per captcha type. Run one from the repository
root with the Java source launcher:

```bash
mvn -q compile
mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime
java -cp "target/classes:$(cat target/classpath.txt)" examples/quickstart.java
```

## Usage

The client is immutable, thread-safe and reuses connections: create one and share it.

```java
SolverUnoClient client = SolverUnoClient.builder()
        .apiKey(System.getenv("SOLVER_UNO_KEY"))  // default: SOLVER_UNO_KEY
        .timeout(Duration.ofSeconds(130))         // per attempt (default)
        .maxRetries(3)                            // default
        .build();
```

**Raw form.** Any type slug plus a parameter map with the wire names gives the same request as a builder:

```java
Task task = client.solve(TaskRequest.raw("turnstile", Map.of(
        "websiteURL", "https://example.com/login",
        "websiteKey", "0x4AAAAAAAXXXXXXXXXXXXXX")));
```

**`wait` and idempotency key.** `wait` (1..120 s) bounds how long the server holds the request. Every `solve` call
sends an `Idempotency-Key`: a random UUID unless you pass your own (1..128 printable ASCII). Repeating a key within
24 hours reattaches to the same task with no second charge.

```java
Task task = client.solve(new Turnstile("https://example.com/login", "0x4AAAAAAAXXXXXXXXXXXXXX"),
        SolveOptions.builder().waitSeconds(60).idempotencyKey("order-42").build());
```

**Reading the solution.** The fields depend on the type; absent ones are `null` (maps are empty).

```java
Solution s = task.solution();
String token = s.token();                     // token types
String userAgent = s.userAgent();             // reuse it with the same proxy
Map<String, String> cookies = s.cookies();    // cloudflare-challenge, akamai, imperva, kasada
String cookie = s.cookie();                   // datadome, aws-waf
JsonObject raw = s.raw();                     // everything, as received
```

**Get a task.** Returns the task in any status, including `failed`.

```java
Task t = client.getTask(task.id());
```

**Report a solution.** Tell the API whether the site accepted it. Repeats keep the first verdict.

```java
client.reportTask(task.id(), Verdict.INCORRECT);
```

**Balance.** Amounts come as integer milli-cents (1 USD = 100000) and as USD text.

```java
Balance balance = client.getBalance();
System.out.println(balance.balanceUsd() + " " + balance.currency());
```

**Usage.** Inclusive UTC range of at most 90 days, optionally grouped by `day`, `type` or `key`.

```java
Usage usage = client.getUsage(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), "type");
usage.days().forEach(row -> System.out.println(row.type() + " " + row.solved() + " " + row.costUsd()));
```

**Public plans.** Sent without the key.

```java
PublicPlans plans = client.getPublicPlans();
plans.plans().forEach(p -> System.out.println(p.name() + " " + p.finalPriceUsd()));
```

## Captcha types

Builders live in `uno.solver.tasks`. The constructor takes the required parameters in this order; optional ones are
fluent setters (`new Turnstile(url, key).action("login")`). `TaskRequest.TASK_TYPES` lists the 16 slugs.

| Type | Builder | Required parameters | Docs |
|---|---|---|---|
| `recaptcha-v2` | `RecaptchaV2` | `websiteURL`, `websiteKey` | [recaptcha-v2](https://solver.uno/en/captcha/recaptcha-v2) |
| `recaptcha-v3` | `RecaptchaV3` | `websiteURL`, `websiteKey`, `pageAction` | [recaptcha-v3](https://solver.uno/en/captcha/recaptcha-v3) |
| `recaptcha-mobile` (soon) | `RecaptchaMobile` | `appPackageName`, `appKey`, `appAction` | [recaptcha-mobile](https://solver.uno/en/captcha/recaptcha-mobile) |
| `hcaptcha` | `Hcaptcha` | `websiteURL`, `websiteKey` | [hcaptcha](https://solver.uno/en/captcha/hcaptcha) |
| `turnstile` | `Turnstile` | `websiteURL`, `websiteKey` | [turnstile](https://solver.uno/en/captcha/turnstile) |
| `geetest-v3` | `GeetestV3` | `websiteURL`, `gt`, `challenge` | [geetest-v3](https://solver.uno/en/captcha/geetest-v3) |
| `geetest-v4` | `GeetestV4` | `websiteURL`, `captchaId` | [geetest-v4](https://solver.uno/en/captcha/geetest-v4) |
| `funcaptcha` | `Funcaptcha` | `websiteURL`, `websitePublicKey` | [funcaptcha](https://solver.uno/en/captcha/funcaptcha) |
| `datadome` | `Datadome` | `websiteURL`, `captchaUrl`, `proxy`, `userAgent` | [datadome](https://solver.uno/en/captcha/datadome) |
| `cloudflare-challenge` | `CloudflareChallenge` | `websiteURL`, `proxy`, `userAgent` | [cloudflare-challenge](https://solver.uno/en/captcha/cloudflare-challenge) |
| `aws-waf` | `AwsWaf` | `websiteURL`, `websiteKey`, `iv`, `context` | [aws-waf](https://solver.uno/en/captcha/aws-waf) |
| `mtcaptcha` | `Mtcaptcha` | `websiteURL`, `websiteKey` | [mtcaptcha](https://solver.uno/en/captcha/mtcaptcha) |
| `akamai` (soon) | `Akamai` | `websiteURL`, `proxy`, `userAgent` | [akamai](https://solver.uno/en/captcha/akamai) |
| `imperva` (soon) | `Imperva` | `websiteURL`, `scriptUrl`, `cookies`, `proxy` | [imperva](https://solver.uno/en/captcha/imperva) |
| `kasada` (soon) | `Kasada` | `websiteURL`, `proxy`, `userAgent` | [kasada](https://solver.uno/en/captcha/kasada) |
| `image-to-text` | `ImageToText` | `body` (Base64 image; or `ImageToText.fromBytes(bytes)`) | [image-to-text](https://solver.uno/en/captcha/image-to-text) |

Types marked "soon" are not enabled yet: until they open, the API answers `TYPE_DISABLED` (403). The builders exist
so your code is ready.

These catalogue pages are variants of the types above:

| Page | Send as |
|---|---|
| [reCAPTCHA Enterprise](https://solver.uno/en/captcha/recaptcha-enterprise) | `RecaptchaV2` or `RecaptchaV3` with `.isEnterprise(true)` |
| [hCaptcha Enterprise](https://solver.uno/en/captcha/hcaptcha-enterprise) | `Hcaptcha` with `.isEnterprise(true)` |
| [Cloudflare WAF](https://solver.uno/en/captcha/cloudflare-waf) | `CloudflareChallenge` with `.variant("waf")` |
| [Cloudflare interstitial](https://solver.uno/en/captcha/cloudflare-interstitial) | `CloudflareChallenge` with `.variant("interstitial")` |
| [Cloudflare Under Attack Mode](https://solver.uno/en/captcha/cloudflare-uam) | `CloudflareChallenge` with `.variant("uam")` |
| [Cloudflare JS challenge](https://solver.uno/en/captcha/cloudflare-js-challenge) | `CloudflareChallenge` with `.variant("js")` |

## Errors

All exceptions are unchecked and extend `uno.solver.SolverUnoException`. API errors are classified by HTTP status,
so a new error code still lands in the right class; the code itself is kept as a string (`ErrorCode` has constants).

| Exception | When | Codes |
|---|---|---|
| `ConfigurationException` | missing key, bad base URL, bad `wait`, bad idempotency key, bad verdict; before any request | |
| `ApiException` | any other non-2xx answer; `status()`, `code()`, `requestId()`, `docs()`, `fields()`, `retryAfter()`, `body()`, `idempotencyKey()` | |
| `ValidationException` | 400 | `VALIDATION_FAILED` (`fields()` says which) |
| `AuthenticationException` | 401 | `KEY_INVALID`, `KEY_REVOKED`, `KEY_EXPIRED` |
| `InsufficientFundsException` | 402 | `BALANCE_INSUFFICIENT`, `BUDGET_EXCEEDED` |
| `PermissionDeniedException` | 403 | `IP_NOT_ALLOWED`, `SCOPE_MISSING`, `TYPE_DISABLED` |
| `NotFoundException` | 404 | `TASK_NOT_FOUND` |
| `RateLimitException` | 429 | `RATE_LIMITED`, `DAILY_LIMIT_REACHED` |
| `ServerException` | any 5xx | `INTERNAL_ERROR`, `NO_PROVIDER`, `MAINTENANCE`; proxy pages without a code |
| `TaskFailedException` | `solve` got a finished task with status `failed`; `task()`, `code()`, `idempotencyKey()` | `TASK_TIMEOUT`, `NO_PROVIDER` |
| `NetworkException` | DNS, connect, TLS, reset or timeout; `isTimeout()`, `getCause()`, `idempotencyKey()` | |
| `SolverUnoException` | a 2xx body that could not be decoded | |

```java
try {
    Task task = client.solve(new Turnstile("https://example.com/login", "0x4AAAAAAAXXXXXXXXXXXXXX"));
    System.out.println(task.solution().token());
} catch (AuthenticationException e) {
    System.err.println("Key rejected: " + e.code());
} catch (ValidationException e) {
    e.fields().forEach(f -> System.err.println(f.field() + ": " + f.message()));
} catch (InsufficientFundsException e) {
    System.err.println("Top up the balance: " + e.code());
} catch (TaskFailedException e) {
    System.err.println("Not solved, not charged: " + e.code());
} catch (NetworkException e) {
    System.err.println("Network problem (timeout: " + e.isTimeout() + "), retry with key " + e.idempotencyKey());
}
```

The key never appears in messages, exceptions or `toString()`. The SDK does not log.

## Retries and timeouts

Every method retries up to `maxRetries` times (default 3, so up to 4 attempts) on network errors, `429 RATE_LIMITED`
and HTTP 500, 502, 503 and 504. It does not retry `429 DAILY_LIMIT_REACHED` (it lasts until midnight UTC), other 4xx
answers, or a failed task.

The wait before retry `n` is the `Retry-After` header when the server sends one, otherwise 1, 2, 4, 8, then 16
seconds, plus random jitter of up to the same amount. When `Retry-After` is above 60 seconds the error is raised at
once so you can decide; `retryAfter()` carries the value.

Each attempt has a 130 second timeout, connect plus full response, sized for `wait` = 120 plus a margin. A `solve`
call sends the same idempotency key on every attempt, so a retry never creates a second task, and the key is exposed
on the exception (`idempotencyKey()`) so you can repeat the call later and reattach to the same task. Disable retries
with `.maxRetries(0)`.

## Links

- Website: https://solver.uno
- Documentation: https://solver.uno/en/docs
- API reference: https://solver.uno/en/docs/api
- OpenAPI: https://solver.uno/openapi.json
- Errors: https://solver.uno/en/docs/errors
- llms.txt: https://solver.uno/llms.txt
- llms-full.txt: https://solver.uno/llms-full.txt
- agents.md: https://solver.uno/agents.md
- Telegram: https://t.me/solveruno
- Pricing: https://solver.uno/en/pricing

## License

MIT, see [LICENSE](LICENSE).
