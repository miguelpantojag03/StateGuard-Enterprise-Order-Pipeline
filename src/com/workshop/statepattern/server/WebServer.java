package com.workshop.statepattern.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.workshop.statepattern.context.OrderContext;
import com.workshop.statepattern.model.OrderItem;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.List;

/**
 * WebServer — Exposes the State Pattern logic through a REST API and serves the Frontend UI.
 */
public class WebServer {

    private OrderContext currentOrder;

    public void start() throws IOException {
        // Initialize an empty/default order to start
        currentOrder = createNewOrder();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // API Endpoint for getting order state
        server.createContext("/api/order", new ApiHandler());

        // API Endpoint for performing actions
        server.createContext("/api/order/action", new ActionHandler());

        // API Endpoint for creating custom orders
        server.createContext("/api/order/create", new CreateHandler());

        // Static Files Endpoint
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("✅ Web Server is running! Open your browser to: http://localhost:8080/");
    }

    private OrderContext createNewOrder() {
        return new OrderContext("Web Customer", List.of(
                new OrderItem("Wireless Headphones", 1, 149.99),
                new OrderItem("Smartphone Stand", 2, 19.99)
        ));
    }

    // --- Handlers ---

    private class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                sendJsonResponse(exchange, 200, buildOrderJson());
            } else {
                sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        }
    }

    private class ActionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                boolean actionTaken = true;
                
                // Parse simple query param (e.g., /api/order/action?type=confirm)
                String query = exchange.getRequestURI().getQuery();
                String actionStr = "";
                if (query != null && query.contains("type=")) {
                    actionStr = query.split("type=")[1].split("&")[0];
                }

                String previousState = currentOrder.getCurrentState().getStateName();

                switch (actionStr) {
                    case "confirm": currentOrder.confirm(); break;
                    case "ship":    currentOrder.ship(); break;
                    case "deliver": currentOrder.deliver(); break;
                    case "cancel":  currentOrder.cancel(); break;
                    case "reset":   currentOrder = createNewOrder(); break;
                    default:        actionTaken = false; break; // Invalid action
                }

                if (actionTaken) {
                    String newState = currentOrder.getCurrentState().getStateName();
                    String message = previousState.equals(newState) 
                                     ? "Action rejected by state: " + previousState 
                                     : "State transitioned to: " + newState;
                                     
                    String json = String.format("{\"success\": true, \"message\": \"%s\", \"order\": %s}", message, buildOrderJson());
                    sendJsonResponse(exchange, 200, json);
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\": \"Invalid action type.\"}");
                }
            } else {
                sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        }
    }

    private class CreateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                String cust = "Custom User";
                String prod = "Custom Item";
                int qty = 1;
                double price = 10.0;
                
                if (query != null) {
                    for (String param : query.split("&")) {
                        String[] pair = param.split("=");
                        if (pair.length > 1) {
                            String key = pair[0];
                            String val = java.net.URLDecoder.decode(pair[1], "UTF-8");
                            if ("customer".equals(key)) cust = val;
                            if ("product".equals(key)) prod = val;
                            if ("qty".equals(key)) qty = Integer.parseInt(val);
                            if ("price".equals(key)) price = Double.parseDouble(val);
                        }
                    }
                }
                
                currentOrder = new OrderContext(cust, List.of(new OrderItem(prod, qty, price)));
                String json = String.format("{\"success\": true, \"message\": \"Order created!\", \"order\": %s}", buildOrderJson());
                sendJsonResponse(exchange, 201, json);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
            }
        }
    }

    private class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/") || path.isEmpty()) {
                path = "/index.html";
            }

            File file = new File("public" + path);
            if (file.exists() && !file.isDirectory()) {
                String contentType = "text/plain";
                if (path.endsWith(".html")) contentType = "text/html";
                if (path.endsWith(".css"))  contentType = "text/css";
                if (path.endsWith(".js"))   contentType = "application/javascript";

                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, file.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    Files.copy(file.toPath(), os);
                }
            } else {
                String response = "404 (Not Found)\n";
                exchange.sendResponseHeaders(404, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            }
        }
    }

    // --- Helpers ---

    private String buildOrderJson() {
        return String.format(
            "{\"orderId\": \"%s\", \"customer\": \"%s\", \"state\": \"%s\", \"total\": %.2f}",
            currentOrder.getOrderId(),
            currentOrder.getCustomerName(),
            currentOrder.getCurrentState().getStateName(),
            currentOrder.calculateTotal()
        );
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, String jsonResponse) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] responseBytes = jsonResponse.getBytes("UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
}
