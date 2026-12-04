
package com.example;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class App {

    public static String getMessage() {
        return "Hello!NUX ssolution magesh.com deployed using Jenkins CI/CD!";
    }

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8081), 0
        );

        server.createContext("/", exchange -> {

            String response = getMessage();

            exchange.getResponseHeaders()
                .set("Content-Type", "text/plain; charset=UTF-8");

            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.start();

        System.out.println("Application running on port 8081");
    }
}
