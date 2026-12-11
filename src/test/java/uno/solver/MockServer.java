package uno.solver;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/** In-process HTTP server on 127.0.0.1 that records every request and answers from a script. */
final class MockServer implements AutoCloseable {
    record Recorded(String method, String path, String query, Headers headers, String body) {
        String header(String name) {
            return headers.getFirst(name);
        }
    }

    record Reply(int status, Map<String, String> headers, String body, long delayMillis) {
        static Reply json(int status, String body) {
            Map<String, String> h = new LinkedHashMap<>();
            h.put("Content-Type", "application/json");
            return new Reply(status, h, body, 0);
        }

        static Reply error(int status, String code, String message, String requestId) {
            String body = "{\"error\":{\"code\":\"" + code + "\",\"message\":\"" + message
                    + "\",\"docs\":\"https://solver.uno/en/docs/errors#" + code.toLowerCase() + "\",\"requestId\":\""
                    + requestId + "\"}}";
            return json(status, body).header("X-Request-Id", requestId);
        }

        Reply header(String name, String value) {
            Map<String, String> h = new LinkedHashMap<>(headers);
            h.put(name, value);
            return new Reply(status, h, body, delayMillis);
        }

        Reply delay(long millis) {
            return new Reply(status, headers, body, millis);
        }
    }

    final List<Recorded> requests = new CopyOnWriteArrayList<>();
    private final HttpServer server;
    private final ExecutorService pool = Executors.newCachedThreadPool();

    MockServer(Function<Recorded, Reply> handler) throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(pool);
        server.createContext("/", exchange -> {
            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Headers headers = new Headers();
                headers.putAll(exchange.getRequestHeaders());
                Recorded rec = new Recorded(exchange.getRequestMethod(), exchange.getRequestURI().getRawPath(),
                        exchange.getRequestURI().getRawQuery(), headers, body);
                requests.add(rec);
                Reply reply = handler.apply(rec);
                if (reply.delayMillis() > 0) {
                    Thread.sleep(reply.delayMillis());
                }
                reply.headers().forEach((k, v) -> exchange.getResponseHeaders().add(k, v));
                byte[] out = reply.body() == null ? new byte[0] : reply.body().getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(reply.status(), out.length == 0 ? -1 : out.length);
                if (out.length > 0) {
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(out);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IOException ignored) {
                // the client went away (timeout tests)
            } finally {
                exchange.close();
            }
        });
        server.start();
    }

    /** Answers with the replies in order, repeating the last one. */
    static Function<Recorded, Reply> sequence(Reply... replies) {
        AtomicInteger next = new AtomicInteger();
        return rec -> replies[Math.min(next.getAndIncrement(), replies.length - 1)];
    }

    String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
        pool.shutdownNow();
    }
}
