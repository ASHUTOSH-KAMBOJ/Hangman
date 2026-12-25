import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public final class BrowserGameServer {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8000;
    private static final Path WEB_ROOT = Path.of("web").toAbsolutePath().normalize();
    private static final URI GAME_URL = URI.create("http://" + HOST + ":" + PORT + "/");

    private BrowserGameServer() {}

    public static void main(String[] args) throws IOException {
        if (!Files.isDirectory(WEB_ROOT)) {
            throw new IllegalStateException("Cannot find the web folder at " + WEB_ROOT
                    + ". Set the run configuration working directory to the Hangman project root.");
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(HOST, PORT), 0);
        server.createContext("/", BrowserGameServer::serveFile);
        ExecutorService executor = Executors.newFixedThreadPool(4);
        server.setExecutor(executor);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop(0);
            executor.shutdownNow();
        }));
        server.start();

        System.out.println("Hangman is running at " + GAME_URL);
        System.out.println("Stop the server with the IntelliJ Stop button or Ctrl+C.");
        openBrowser();
    }

    static void serveFile(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();
        if (requestPath.equals("/")) requestPath = "/index.html";
        Path file = WEB_ROOT.resolve(requestPath.substring(1)).normalize();
        if (!file.startsWith(WEB_ROOT)) {
            exchange.sendResponseHeaders(403, -1);
            exchange.close();
            return;
        }
        if (!Files.isRegularFile(file)) {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }

        byte[] body = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType(file));
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, body.length);
        try (var output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    static String contentType(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        if (name.endsWith(".png")) return "image/png";
        return "application/octet-stream";
    }

    private static void openBrowser() {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            System.out.println("Open this address in your browser: " + GAME_URL);
            return;
        }
        try {
            Desktop.getDesktop().browse(GAME_URL);
        } catch (IOException exception) {
            System.out.println("Open this address in your browser: " + GAME_URL);
        }
    }
}
