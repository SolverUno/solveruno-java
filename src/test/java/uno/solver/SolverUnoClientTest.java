package uno.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static uno.solver.Fixtures.KEY;

import java.net.ServerSocket;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import uno.solver.MockServer.Reply;
import uno.solver.tasks.Turnstile;

class SolverUnoClientTest {
    private static final Pattern UUID_V4 =
            Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}");
    private static final String TURNSTILE_BODY = "{\"type\":\"turnstile\",\"websiteURL\":\"https://example.com/login\","
            + "\"websiteKey\":\"0x4AAAAAAAXXXXXXXXXXXXXX\"}";

    private static Turnstile turnstile() {
        return new Turnstile("https://example.com/login", "0x4AAAAAAAXXXXXXXXXXXXXX");
    }

    private static SolverUnoClient.Builder builder(MockServer server) {
        return SolverUnoClient.builder().apiKey(KEY).baseUrl(server.baseUrl()).sleeper(ms -> { });
    }

    @Test
    void solveSuccess() throws Exception {
        try (MockServer server = new MockServer(rec -> Reply.json(200, Fixtures.TASK_READY))) {
            SolverUnoClient client = builder(server).build();
            Task task = client.solve(turnstile());
            assertEquals(1, server.requests.size());
            MockServer.Recorded rec = server.requests.get(0);
            assertEquals("POST", rec.method());
            assertEquals("/v1/solve", rec.path());
            assertNull(rec.query());
            assertEquals("Bearer " + KEY, rec.header("Authorization"));
            assertEquals("solveruno-java/0.1.0", rec.header("User-Agent"));
            assertEquals("application/json", rec.header("Content-Type"));
            assertEquals("application/json", rec.header("Accept"));
            assertTrue(UUID_V4.matcher(rec.header("Idempotency-Key")).matches(), rec.header("Idempotency-Key"));
            assertEquals(TURNSTILE_BODY, rec.body());
            assertEquals("ready", task.status());
            assertTrue(task.isReady());
            assertEquals("uno_test_9f2c41d07a8e4b6c93d15e0a7b2c8f64", task.solution().token());
            assertEquals(Instant.parse("2026-11-04T12:00:01Z"), task.finishedAt());
            assertNull(task.costMilliCents());

            client.solve(turnstile(), SolveOptions.builder().waitSeconds(30).build());
            assertEquals("wait=30", server.requests.get(1).query());
        }
    }

    @Test
    void solveTaskFailed() throws Exception {
        try (MockServer server = new MockServer(rec -> Reply.json(200, Fixtures.TASK_FAILED))) {
            TaskFailedException e = assertThrows(TaskFailedException.class,
                    () -> builder(server).build().solve(turnstile()));
            assertEquals("TASK_TIMEOUT", e.code());
            assertNotNull(e.task());
            assertEquals("failed", e.task().status());
            assertEquals("0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d21", e.task().id());
            assertEquals(server.requests.get(0).header("Idempotency-Key"), e.idempotencyKey());
            assertEquals(1, server.requests.size());
        }
    }

    @Test
    void authError() throws Exception {
        try (MockServer server = new MockServer(
                rec -> Reply.error(401, "KEY_INVALID", "The API key is not valid.", "req_test_1"))) {
            SolverUnoClient client = builder(server).build();
            AuthenticationException e = assertThrows(AuthenticationException.class, () -> client.solve(turnstile()));
            assertEquals(401, e.status());
            assertEquals("KEY_INVALID", e.code());
            assertEquals("req_test_1", e.requestId());
            assertEquals("https://solver.uno/en/docs/errors#key_invalid", e.docs());
            assertTrue(e.body().contains("KEY_INVALID"));
            assertEquals("401 KEY_INVALID: The API key is not valid. (request req_test_1)", e.getMessage());
            assertEquals(1, server.requests.size());
            assertFalse(e.getMessage().contains(KEY));
            assertFalse(e.toString().contains(KEY));
            assertFalse(client.toString().contains(KEY));
        }
    }

    @Test
    void validationError() throws Exception {
        String body = "{\"error\":{\"code\":\"VALIDATION_FAILED\",\"message\":\"Invalid request.\","
                + "\"docs\":\"https://solver.uno/en/docs/errors#validation_failed\",\"requestId\":\"req_test_3\","
                + "\"fields\":[{\"field\":\"websiteKey\",\"message\":\"is required\"}]}}";
        try (MockServer server = new MockServer(rec -> Reply.json(400, body))) {
            ValidationException e = assertThrows(ValidationException.class,
                    () -> builder(server).build().solve(turnstile()));
            assertEquals("VALIDATION_FAILED", e.code());
            assertEquals(1, e.fields().size());
            assertEquals("websiteKey", e.fields().get(0).field());
            assertEquals("is required", e.fields().get(0).message());
            assertEquals(1, server.requests.size());
        }
    }

    @Test
    void balanceError() throws Exception {
        try (MockServer server = new MockServer(
                rec -> Reply.error(402, "BALANCE_INSUFFICIENT", "The balance is empty.", "req_test_4"))) {
            InsufficientFundsException e = assertThrows(InsufficientFundsException.class,
                    () -> builder(server).build().solve(turnstile()));
            assertEquals("BALANCE_INSUFFICIENT", e.code());
            assertEquals(1, server.requests.size());
        }
    }

    @Test
    void rateLimitRetryAfter() throws Exception {
        try (MockServer server = new MockServer(MockServer.sequence(
                Reply.error(429, "RATE_LIMITED", "Too many requests.", "req_test_5").header("Retry-After", "1"),
                Reply.json(200, Fixtures.TASK_READY)))) {
            // real clock: no sleeper override
            SolverUnoClient client = SolverUnoClient.builder().apiKey(KEY).baseUrl(server.baseUrl()).build();
            long start = System.nanoTime();
            Task task = client.solve(turnstile());
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            assertEquals("ready", task.status());
            assertEquals(2, server.requests.size());
            assertTrue(elapsedMs >= 1000, "elapsed " + elapsedMs + " ms");
            assertEquals(server.requests.get(0).header("Idempotency-Key"),
                    server.requests.get(1).header("Idempotency-Key"));
        }
    }

    @Test
    void dailyLimitNotRetried() throws Exception {
        try (MockServer server = new MockServer(rec -> Reply.error(429, "DAILY_LIMIT_REACHED",
                "Daily limit reached.", "req_test_6").header("Retry-After", "1"))) {
            RateLimitException e = assertThrows(RateLimitException.class,
                    () -> builder(server).build().solve(turnstile()));
            assertEquals("DAILY_LIMIT_REACHED", e.code());
            assertEquals(1, e.retryAfter().getAsInt());
            assertEquals(1, server.requests.size());
        }
    }

    @Test
    void serverErrorExhausted() throws Exception {
        try (MockServer server = new MockServer(
                rec -> Reply.error(500, "INTERNAL_ERROR", "Internal error.", "req_test_7"))) {
            ServerException e = assertThrows(ServerException.class,
                    () -> builder(server).maxRetries(2).build().solve(turnstile()));
            assertEquals("INTERNAL_ERROR", e.code());
            assertEquals(3, server.requests.size());
            assertEquals(server.requests.get(0).header("Idempotency-Key"), e.idempotencyKey());
        }
    }

    @Test
    void timeout() throws Exception {
        try (MockServer server = new MockServer(rec -> Reply.json(200, Fixtures.TASK_READY).delay(2000))) {
            SolverUnoClient client = builder(server).timeout(Duration.ofMillis(500)).maxRetries(0).build();
            long start = System.nanoTime();
            NetworkException e = assertThrows(NetworkException.class, () -> client.solve(turnstile()));
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            assertTrue(e.isTimeout());
            assertNotNull(e.idempotencyKey());
            assertTrue(elapsedMs < 2000, "elapsed " + elapsedMs + " ms");
        }
    }

    @Test
    void idempotencyKeyReuse() throws Exception {
        Reply busy = Reply.error(503, "NO_PROVIDER", "No provider.", "req_test_8").header("Retry-After", "0");
        Reply ready = Reply.json(200, Fixtures.TASK_READY);
        try (MockServer server = new MockServer(MockServer.sequence(busy, ready))) {
            SolverUnoClient client = builder(server).build();
            client.solve(turnstile());
            assertEquals(2, server.requests.size());
            String first = server.requests.get(0).header("Idempotency-Key");
            assertEquals(first, server.requests.get(1).header("Idempotency-Key"));

            client.solve(turnstile());
            assertNotEquals(first, server.requests.get(2).header("Idempotency-Key"));

            client.solve(turnstile(), SolveOptions.builder().idempotencyKey("order-42").build());
            assertEquals("order-42", server.requests.get(3).header("Idempotency-Key"));
        }
    }

    @Test
    void connectionRefused() throws Exception {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        SolverUnoClient client = SolverUnoClient.builder().apiKey(KEY).baseUrl("http://127.0.0.1:" + port)
                .maxRetries(0).build();
        NetworkException e = assertThrows(NetworkException.class, () -> client.solve(turnstile()));
        assertFalse(e.isTimeout());
        assertNotNull(e.getCause());
    }

    @Test
    void getTask() throws Exception {
        try (MockServer server = new MockServer(rec -> rec.path().endsWith("4d21")
                ? Reply.json(200, Fixtures.TASK_FAILED)
                : Reply.error(404, "TASK_NOT_FOUND", "Task not found.", "req_test_9"))) {
            SolverUnoClient client = builder(server).build();
            Task task = client.getTask("0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d21");
            assertEquals("failed", task.status());
            assertEquals("TASK_TIMEOUT", task.error().code());
            assertEquals("GET", server.requests.get(0).method());
            assertEquals("/v1/tasks/0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d21", server.requests.get(0).path());
            assertNull(server.requests.get(0).header("Idempotency-Key"));

            NotFoundException e = assertThrows(NotFoundException.class,
                    () -> client.getTask("0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d99"));
            assertEquals("TASK_NOT_FOUND", e.code());
            assertNull(e.idempotencyKey());
        }
    }

    @Test
    void reportTask() throws Exception {
        try (MockServer server = new MockServer(rec -> new Reply(204, Map.of(), null, 0))) {
            builder(server).build().reportTask("0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d20", Verdict.GOOD);
            assertEquals(1, server.requests.size());
            MockServer.Recorded rec = server.requests.get(0);
            assertEquals("POST", rec.method());
            assertEquals("/v1/tasks/0193a5b2-7c41-7e2a-9f3d-5b8c1e6a4d20/report", rec.path());
            assertEquals("{\"verdict\":\"good\"}", rec.body());
            assertEquals("application/json", rec.header("Content-Type"));
        }
    }

    @Test
    void accountAndPlans() throws Exception {
        try (MockServer server = new MockServer(rec -> {
            switch (rec.path()) {
                case "/v1/balance":
                    return Reply.json(200, Fixtures.BALANCE);
                case "/v1/usage":
                    return Reply.json(200, Fixtures.USAGE);
                case "/v1/public/plans":
                    return Reply.json(200, Fixtures.PLANS);
                default:
                    return Reply.error(404, "TASK_NOT_FOUND", "Not found.", "req_test_10");
            }
        })) {
            SolverUnoClient client = builder(server).build();

            Balance balance = client.getBalance();
            assertEquals(1250000L, balance.balanceMilliCents());
            assertEquals("12.50", balance.balanceUsd());
            assertEquals("USD", balance.currency());
            assertEquals("Bearer " + KEY, server.requests.get(0).header("Authorization"));

            Usage usage = client.getUsage(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 4), "type");
            assertEquals("from=2026-11-01&to=2026-11-04&groupBy=type", server.requests.get(1).query());
            assertEquals("2026-11-01", usage.from());
            assertEquals(1, usage.days().size());
            UsageRow row = usage.days().get(0);
            assertEquals("turnstile", row.type());
            assertNull(row.date());
            assertEquals(120, row.solved());
            assertEquals(3, row.failed());
            assertEquals(12000L, row.costMilliCents());
            assertEquals("0.12", row.costUsd());

            PublicPlans plans = client.getPublicPlans();
            assertNull(server.requests.get(2).header("Authorization"));
            assertEquals(Instant.parse("2026-11-04T12:00:00Z"), plans.generatedAt());
            Plan plan = plans.plans().get(0);
            assertEquals("unlimited", plan.kind());
            assertEquals("daily", plan.period());
            assertEquals(15000000L, plan.finalPriceMilliCents());
            assertEquals(3500, plan.solvesPerMinute());
            assertEquals(1500, plan.threadLimit());
            assertNull(plan.rpsLimit());
            assertNull(plan.dailySolveLimit());
            assertEquals(java.util.List.of("turnstile"), plan.allowedTypes());
        }
    }

    @Test
    void configuration() throws Exception {
        SolverUnoClient fromEnv = SolverUnoClient.builder().env(name -> " uno_test_env ").build();
        assertNotNull(fromEnv);

        try (MockServer server = new MockServer(rec -> Reply.json(200, Fixtures.BALANCE))) {
            SolverUnoClient.builder().env(name -> "uno_test_env").baseUrl(server.baseUrl()).build().getBalance();
            assertEquals("Bearer uno_test_env", server.requests.get(0).header("Authorization"));
            SolverUnoClient.builder().apiKey("uno_test_arg").env(name -> "uno_test_env")
                    .baseUrl(server.baseUrl()).build().getBalance();
            assertEquals("Bearer uno_test_arg", server.requests.get(1).header("Authorization"));
            SolverUnoClient.builder().apiKey("   ").env(name -> "uno_test_env")
                    .baseUrl(server.baseUrl()).build().getBalance();
            assertEquals("Bearer uno_test_env", server.requests.get(2).header("Authorization"));

            assertThrows(ConfigurationException.class, () -> SolverUnoClient.builder().env(name -> null).build());
            assertThrows(ConfigurationException.class, () -> SolverUnoClient.builder().env(name -> "  ").build());
            assertEquals(3, server.requests.size());

            assertThrows(ConfigurationException.class,
                    () -> SolverUnoClient.builder().apiKey(KEY).baseUrl("http://example.com").build());
            int port = Integer.parseInt(server.baseUrl().substring(server.baseUrl().lastIndexOf(':') + 1));
            SolverUnoClient local = SolverUnoClient.builder().apiKey(KEY).baseUrl("http://127.0.0.1:" + port + "/")
                    .build();
            assertEquals("http://127.0.0.1:" + port, local.baseUrl());
            assertEquals("https://api.solver.uno", SolverUnoClient.builder().apiKey(KEY).build().baseUrl());
        }

        assertThrows(ConfigurationException.class, () -> SolveOptions.builder().waitSeconds(0).build());
        assertThrows(ConfigurationException.class, () -> SolveOptions.builder().waitSeconds(121).build());
        assertEquals(120, SolveOptions.builder().waitSeconds(120).build().waitSeconds().getAsInt());
        assertThrows(ConfigurationException.class,
                () -> SolveOptions.builder().idempotencyKey("k".repeat(129)).build());
        assertEquals("k".repeat(128),
                SolveOptions.builder().idempotencyKey("k".repeat(128)).build().idempotencyKey().get());
        assertThrows(ConfigurationException.class, () -> TaskRequest.raw("", Map.of()));
        assertThrows(ConfigurationException.class,
                () -> SolverUnoClient.builder().apiKey(KEY).build().reportTask("id", null));
        assertEquals("0.1.0", SolverUnoClient.VERSION);
    }

    @Test
    void nonJsonError() throws Exception {
        String html = "<html><body>502 Bad Gateway</body></html>";
        try (MockServer server = new MockServer(rec -> new Reply(502, Map.of("Content-Type", "text/html"), html, 0))) {
            ServerException e = assertThrows(ServerException.class,
                    () -> builder(server).maxRetries(0).build().solve(turnstile()));
            assertEquals(502, e.status());
            assertNull(e.code());
            assertEquals(html, e.body());
            assertEquals(1, server.requests.size());
        }
    }

    @Test
    void rawRequestMatchesBuilder() throws Exception {
        try (MockServer server = new MockServer(rec -> Reply.json(200, Fixtures.TASK_READY))) {
            builder(server).build().solve(TaskRequest.raw("turnstile", Map.of(
                    "websiteURL", "https://example.com/login")));
            assertEquals("{\"type\":\"turnstile\",\"websiteURL\":\"https://example.com/login\"}",
                    server.requests.get(0).body());
        }
    }
}
