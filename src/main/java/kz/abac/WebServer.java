package kz.abac;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import kz.abac.engine.DefaultPolicyEngine;
import kz.abac.loader.PolicyLoader;
import kz.abac.model.AccessRequest;
import kz.abac.model.Decision;

/** Lightweight browser interface for the existing ABAC policy engine. */
public final class WebServer {
    private WebServer() {}

    public static void start(int port) throws IOException {
        var loader = new PolicyLoader();
        var rules = loader.parse(new String(Main.class.getResourceAsStream("/policies.json").readAllBytes(), StandardCharsets.UTF_8));
        var engine = new DefaultPolicyEngine(rules);
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) { send(exchange, 405, "text/plain; charset=utf-8", "Method not allowed"); return; }
            try (var in = Main.class.getResourceAsStream("/web/index.html")) {
                if (in == null) { send(exchange, 500, "text/plain; charset=utf-8", "Web page not found"); return; }
                send(exchange, 200, "text/html; charset=utf-8", new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        });
        server.createContext("/evaluate", exchange -> {
            if (!"POST".equals(exchange.getRequestMethod())) { send(exchange, 405, "application/json; charset=utf-8", "{\"error\":\"POST required\"}"); return; }
            try {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String,String> p = parse(body);
                var request = new AccessRequest(AccessRequest.fields(p.get("role"), p.get("device"), p.get("location"), p.get("time"), p.get("resource"), p.get("action")));
                Decision d = engine.evaluate(request);
                String json = "{\"effect\":\"" + d.effect() + "\",\"reason\":\"" + d.reason() + "\",\"rules\":\"" + escape(String.join(", ", d.matchedRules())) + "\"}";
                send(exchange, 200, "application/json; charset=utf-8", json);
            } catch (Exception ex) {
                send(exchange, 400, "application/json; charset=utf-8", "{\"effect\":\"DENY\",\"reason\":\"INVALID_REQUEST\",\"rules\":\"\"}");
            }
        });
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("ABAC website is running: http://localhost:" + port);
        System.out.println("To stop, press Ctrl+C in this terminal.");
    }

    private static Map<String,String> parse(String body) {
        Map<String,String> result = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) result.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8), URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }
        return result;
    }
    private static String escape(String s) { return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n"); }
    private static void send(HttpExchange e, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", type);
        e.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        e.sendResponseHeaders(status, bytes.length);
        try (var out = e.getResponseBody()) { out.write(bytes); }
    }
}
