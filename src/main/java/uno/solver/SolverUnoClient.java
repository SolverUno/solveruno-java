package uno.solver;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;

/**
 * Client for the solver.uno API. Immutable and safe to share across threads; it reuses connections.
 *
 * <pre>{@code
 * SolverUnoClient client = new SolverUnoClient(); // key from SOLVER_UNO_KEY
 * Task task = client.solve(new Turnstile("https://example.com/login", "0x4AAAAAAAXXXXXXXXXXXXXX"));
 * System.out.println(task.solution().token());
 * }</pre>
 */
public final class SolverUnoClient {
    public static final String VERSION = "0.1.0";
    public static final String DEFAULT_BASE_URL = "https://api.solver.uno";
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(130);
    public static final int DEFAULT_MAX_RETRIES = 3;
    static final String USER_AGENT = "solveruno-java/" + VERSION;
    static final String ENV_KEY = "SOLVER_UNO_KEY";

    private final String apiKey;
    private final String baseUrl;
    private final Duration timeout;
    private final int maxRetries;
    private final HttpClient http;
    private final Sleeper sleeper;

    /** A client with every default; the key comes from {@code SOLVER_UNO_KEY}. */
    public SolverUnoClient() {
        this(new Builder());
    }

    private SolverUnoClient(Builder b) {
        this.apiKey = resolveKey(b.apiKey, b.env);
        this.baseUrl = normalizeBaseUrl(b.baseUrl);
        if (b.timeout == null || b.timeout.isZero() || b.timeout.isNegative()) {
            throw new ConfigurationException("timeout must be positive");
        }
        if (b.maxRetries < 0) {
            throw new ConfigurationException("maxRetries must not be negative");
        }
        this.timeout = b.timeout;
        this.maxRetries = b.maxRetries;
        this.http = b.httpClient != null ? b.httpClient : HttpClient.newBuilder().connectTimeout(b.timeout).build();
        this.sleeper = b.sleeper;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** The base URL in use, without a trailing slash. */
    public String baseUrl() {
        return baseUrl;
    }

    /** The timeout of one HTTP attempt. */
    public Duration timeout() {
        return timeout;
    }

    /** Retries after the first attempt. */
    public int maxRetries() {
        return maxRetries;
    }

    @Override
    public String toString() {
        return "SolverUnoClient{baseUrl=" + baseUrl + ", apiKey=***, timeout=" + timeout + ", maxRetries="
                + maxRetries + "}";
    }

    /** Solves one captcha and blocks until the task is finished (up to 120 s on the server). */
    public Task solve(TaskRequest request) {
        return solve(request, SolveOptions.DEFAULT);
    }

    /**
     * Solves one captcha.
     *
     * @return the ready task
     * @throws TaskFailedException when the task finished as failed (not charged, not retried)
     * @throws ApiException        on a non-2xx answer after retries
     * @throws NetworkException    when the API could not be reached after retries
     */
    public Task solve(TaskRequest request, SolveOptions options) {
        if (request == null) {
            throw new ConfigurationException("The task request must not be null");
        }
        String type = request.type();
        if (type == null || type.isBlank()) {
            throw new ConfigurationException("The task type must not be empty");
        }
        SolveOptions opts = options == null ? SolveOptions.DEFAULT : options;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", type);
        Map<String, Object> params = request.params();
        if (params != null) {
            params.forEach((k, v) -> {
                if (k != null && v != null && !"type".equals(k)) {
                    body.put(k, v);
                }
            });
        }
        OptionalInt wait = opts.waitSeconds();
        String path = "/v1/solve" + (wait.isPresent() ? "?wait=" + wait.getAsInt() : "");
        String key = opts.idempotencyKey().orElseGet(() -> UUID.randomUUID().toString());
        HttpResponse<String> res = execute("POST", path, Json.GSON.toJson(body), true, key);
        Task task = decodeTask(res.body());
        if (task.isFailed()) {
            throw new TaskFailedException(task, key);
        }
        return task;
    }

    /** Returns a task in any status, including failed, without throwing for it. */
    public Task getTask(String taskId) {
        return decodeTask(execute("GET", "/v1/tasks/" + escapePath(requireId(taskId)), null, true, null).body());
    }

    /** Reports whether the site accepted the solution. Repeats keep the first verdict. */
    public void reportTask(String taskId, Verdict verdict) {
        if (verdict == null) {
            throw new ConfigurationException("verdict must be GOOD or INCORRECT");
        }
        String json = Json.GSON.toJson(Map.of("verdict", verdict.wireValue()));
        execute("POST", "/v1/tasks/" + escapePath(requireId(taskId)) + "/report", json, true, null);
    }

    /** The available balance. */
    public Balance getBalance() {
        return decode(execute("GET", "/v1/balance", null, true, null).body(), Balance.class);
    }

    /** Usage for an inclusive UTC date range of at most 90 days. */
    public Usage getUsage(LocalDate from, LocalDate to) {
        return getUsage(from, to, null);
    }

    /**
     * Usage for an inclusive UTC date range of at most 90 days.
     *
     * @param groupBy {@code day}, {@code type}, {@code key}, or null for the server default
     */
    public Usage getUsage(LocalDate from, LocalDate to, String groupBy) {
        if (from == null || to == null) {
            throw new ConfigurationException("from and to are required");
        }
        String query = "from=" + from + "&to=" + to;
        if (groupBy != null) {
            query += "&groupBy=" + URLEncoder.encode(groupBy, StandardCharsets.UTF_8);
        }
        return decode(execute("GET", "/v1/usage?" + query, null, true, null).body(), Usage.class);
    }

    /** The public plan list. Sent without the key. */
    public PublicPlans getPublicPlans() {
        return decode(execute("GET", "/v1/public/plans", null, false, null).body(), PublicPlans.class);
    }

    private HttpResponse<String> execute(String method, String pathAndQuery, String json, boolean auth,
                                         String idempotencyKey) {
        URI uri = URI.create(baseUrl + pathAndQuery);
        for (int attempt = 0; ; attempt++) {
            long delay;
            try {
                HttpResponse<String> res = once(method, uri, json, auth, idempotencyKey);
                int status = res.statusCode();
                if (status >= 200 && status < 300) {
                    return res;
                }
                ApiException e = ApiException.from(status, res.body(), res.headers(), idempotencyKey);
                OptionalInt retryAfter = e.retryAfter();
                if (attempt >= maxRetries || !retryable(e)
                        || (retryAfter.isPresent() && retryAfter.getAsInt() > 60)) {
                    throw e;
                }
                delay = backoffMillis(attempt, retryAfter);
            } catch (NetworkException e) {
                if (attempt >= maxRetries) {
                    throw e;
                }
                delay = backoffMillis(attempt, OptionalInt.empty());
            }
            if (delay > 0) {
                try {
                    sleeper.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new SolverUnoException("Interrupted while waiting to retry", ie);
                }
            }
        }
    }

    private HttpResponse<String> once(String method, URI uri, String json, boolean auth, String idempotencyKey) {
        HttpRequest.Builder b = HttpRequest.newBuilder(uri)
                .timeout(timeout)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT);
        if (auth) {
            b.header("Authorization", "Bearer " + apiKey);
        }
        if (idempotencyKey != null) {
            b.header("Idempotency-Key", idempotencyKey);
        }
        if (json != null) {
            b.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));
        } else {
            b.method(method, HttpRequest.BodyPublishers.noBody());
        }
        CompletableFuture<HttpResponse<String>> future =
                http.sendAsync(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        try {
            // The request timeout covers the headers; this bound also covers reading the body.
            return future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new NetworkException("Request timed out after " + timeout.toMillis() + " ms", e, true,
                    idempotencyKey);
        } catch (InterruptedException e) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new SolverUnoException("Interrupted while waiting for the API", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            boolean isTimeout = cause instanceof HttpTimeoutException;
            throw new NetworkException(isTimeout
                    ? "Request timed out after " + timeout.toMillis() + " ms"
                    : "Could not reach the API: " + cause.getClass().getSimpleName(), cause, isTimeout,
                    idempotencyKey);
        }
    }

    static boolean retryable(ApiException e) {
        int s = e.status();
        if (s == 429) {
            return !ErrorCode.DAILY_LIMIT_REACHED.equals(e.code());
        }
        return s == 500 || s == 502 || s == 503 || s == 504;
    }

    /** Retry-After when given, else 1, 2, 4, 8, 16 s; plus uniform jitter up to the same amount. */
    static long backoffMillis(int retry, OptionalInt retryAfter) {
        long base = retryAfter.isPresent()
                ? retryAfter.getAsInt() * 1000L
                : Math.min(1L << Math.min(retry, 4), 16L) * 1000L;
        return base + ThreadLocalRandom.current().nextLong(base + 1);
    }

    private static Task decodeTask(String body) {
        Task task = decode(body, Task.class);
        if (task.id() == null || task.status() == null) {
            throw new SolverUnoException("The API returned a task without id or status");
        }
        return task;
    }

    private static <T> T decode(String body, Class<T> type) {
        T value;
        try {
            value = Json.GSON.fromJson(body, type);
        } catch (RuntimeException e) {
            throw new SolverUnoException("The API returned a body that could not be decoded", e);
        }
        if (value == null) {
            throw new SolverUnoException("The API returned an empty body");
        }
        return value;
    }

    private static String requireId(String taskId) {
        if (taskId == null || taskId.isBlank()) {
            throw new ConfigurationException("The task id must not be empty");
        }
        return taskId;
    }

    static String escapePath(String segment) {
        StringBuilder sb = new StringBuilder();
        for (byte b : segment.getBytes(StandardCharsets.UTF_8)) {
            int c = b & 0xFF;
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '-' || c == '.' || c == '_' || c == '~') {
                sb.append((char) c);
            } else {
                sb.append('%').append(String.format(Locale.ROOT, "%02X", c));
            }
        }
        return sb.toString();
    }

    static String resolveKey(String argument, Function<String, String> env) {
        String key = trimToNull(argument);
        if (key == null) {
            key = trimToNull(env.apply(ENV_KEY));
        }
        if (key == null) {
            throw new ConfigurationException("No API key: pass apiKey(...) or set " + ENV_KEY);
        }
        if (!key.chars().allMatch(c -> c > 0x20 && c < 0x7F)) {
            throw new ConfigurationException("The API key contains characters that are not allowed");
        }
        return key;
    }

    static String normalizeBaseUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ConfigurationException("The base URL must not be empty");
        }
        String url = raw.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new ConfigurationException("The base URL is not a valid URL");
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (host.isEmpty() || uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new ConfigurationException("The base URL is not a valid URL");
        }
        if (scheme.equals("https")) {
            return url;
        }
        if (scheme.equals("http") && (host.equals("localhost") || host.equals("127.0.0.1") || host.equals("[::1]"))) {
            return url;
        }
        throw new ConfigurationException("The base URL must use https:// (http:// only for localhost)");
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    @FunctionalInterface
    interface Sleeper {
        void sleep(long millis) throws InterruptedException;
    }

    /** Builder of {@link SolverUnoClient}. */
    public static final class Builder {
        private String apiKey;
        private String baseUrl = DEFAULT_BASE_URL;
        private Duration timeout = DEFAULT_TIMEOUT;
        private int maxRetries = DEFAULT_MAX_RETRIES;
        private HttpClient httpClient;
        private Function<String, String> env = System::getenv;
        private Sleeper sleeper = Thread::sleep;

        private Builder() {
        }

        /** The API key; when absent or blank, {@code SOLVER_UNO_KEY} is used. */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /** Defaults to {@code https://api.solver.uno}. Must be https, or http for localhost only. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** Per HTTP attempt, connect plus full response. Defaults to 130 s. */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /** Retries after the first attempt. Defaults to 3; 0 disables retries. */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /** A shared {@link HttpClient}, for example with a proxy. */
        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        Builder env(Function<String, String> env) {
            this.env = env;
            return this;
        }

        Builder sleeper(Sleeper sleeper) {
            this.sleeper = sleeper;
            return this;
        }

        /** @throws ConfigurationException when the key is missing or a setting is invalid */
        public SolverUnoClient build() {
            return new SolverUnoClient(this);
        }
    }
}
