// Server.java
// Java's built-in HTTP server — com.sun.net.httpserver (no external libraries needed!)
// Handles API routes that the frontend HTML page calls via fetch()

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Server {

    static StudentManager manager = new StudentManager(); // One shared manager instance

    public static void main(String[] args) throws Exception {

        // Create HTTP server on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Register routes — each route has a handler
        server.createContext("/api/students",  new StudentsHandler());
        server.createContext("/",              new FrontendHandler());

        server.setExecutor(null); // Use default executor
        server.start();

        System.out.println("=========================================");
        System.out.println("  Server running at http://localhost:8080");
        System.out.println("  Open your browser and visit that URL!");
        System.out.println("  Press Ctrl+C to stop the server.");
        System.out.println("=========================================");
    }

    // ── HELPER: Send JSON response ───────────────────
    static void sendJson(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*"); // Allow frontend access
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    // ── HELPER: Read request body ────────────────────
    static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        return new String(is.readAllBytes(), StandardCharsets.UTF_8);
    }

    // ── HELPER: Parse simple JSON manually ──────────
    // Extracts value of a key from a flat JSON string like {"name":"Akshat","id":1}
    static String parseJson(String json, String key) {
        String search = "\"" + key + "\":";
        int start = json.indexOf(search);
        if (start == -1) return "";
        start += search.length();
        // Remove leading quote if string value
        if (json.charAt(start) == '"') {
            start++;
            int end = json.indexOf('"', start);
            return json.substring(start, end);
        } else {
            // Numeric value — ends at comma or }
            int end = start;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}') end++;
            return json.substring(start, end).trim();
        }
    }

    // ── HANDLER: /api/students ───────────────────────
    // GET    /api/students           → get all
    // GET    /api/students?id=1      → search by id
    // GET    /api/students?sort=cgpa → sort by cgpa
    // GET    /api/students?sort=name → sort by name
    // POST   /api/students           → add student
    // PUT    /api/students           → update student
    // DELETE /api/students?id=1      → delete student
    static class StudentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {

            String method = exchange.getRequestMethod();
            String query  = exchange.getRequestURI().getQuery(); // e.g. "id=1" or "sort=cgpa"

            // Handle preflight CORS request from browser
            if (method.equals("OPTIONS")) {
                sendJson(exchange, 204, "");
                return;
            }

            if (method.equals("GET")) {
                if (query != null && query.startsWith("id=")) {
                    int id = Integer.parseInt(query.split("=")[1]);
                    sendJson(exchange, 200, manager.searchByIdJson(id));

                } else if (query != null && query.equals("sort=cgpa")) {
                    sendJson(exchange, 200, manager.sortByCgpaJson());

                } else if (query != null && query.equals("sort=name")) {
                    sendJson(exchange, 200, manager.sortByNameJson());

                } else {
                    sendJson(exchange, 200, manager.getAllJson());
                }

            } else if (method.equals("POST")) {
                String body = readBody(exchange);
                int    id     = Integer.parseInt(parseJson(body, "id"));
                String name   = parseJson(body, "name");
                String branch = parseJson(body, "branch");
                double cgpa   = Double.parseDouble(parseJson(body, "cgpa"));
                String result = manager.addStudent(id, name, branch, cgpa);
                sendJson(exchange, 200, "{\"message\":\"" + result + "\"}");

            } else if (method.equals("PUT")) {
                String body = readBody(exchange);
                int    id     = Integer.parseInt(parseJson(body, "id"));
                String name   = parseJson(body, "name");
                String branch = parseJson(body, "branch");
                double cgpa   = Double.parseDouble(parseJson(body, "cgpa"));
                String result = manager.updateStudent(id, name, branch, cgpa);
                sendJson(exchange, 200, "{\"message\":\"" + result + "\"}");

            } else if (method.equals("DELETE")) {
                int id = Integer.parseInt(query.split("=")[1]);
                String result = manager.deleteStudent(id);
                sendJson(exchange, 200, "{\"message\":\"" + result + "\"}");

            } else {
                sendJson(exchange, 405, "{\"message\":\"Method not allowed\"}");
            }
        }
    }

    // ── HANDLER: / serves the HTML frontend file ─────
    static class FrontendHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            File file = new File("index.html");
            if (!file.exists()) {
                String msg = "index.html not found. Make sure it is in the same folder.";
                exchange.sendResponseHeaders(404, msg.length());
                exchange.getResponseBody().write(msg.getBytes());
                exchange.getResponseBody().close();
                return;
            }
            byte[] bytes = new FileInputStream(file).readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        }
    }
}
