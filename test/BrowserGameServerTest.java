import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BrowserGameServerTest {
    private HttpExchange exchange;
    private Headers responseHeaders;
    private ByteArrayOutputStream responseBody;

    @BeforeEach
    void setUp() {
        exchange = mock(HttpExchange.class);
        responseHeaders = new Headers();
        responseBody = new ByteArrayOutputStream();
        when(exchange.getResponseHeaders()).thenReturn(responseHeaders);
        when(exchange.getResponseBody()).thenReturn(responseBody);
    }

    @Test
    void rootRequestServesTheGamePage() throws IOException {
        givenRequest("GET", "/");

        BrowserGameServer.serveFile(exchange);

        verify(exchange).sendResponseHeaders(eq(200), anyLong());
        assertEquals("text/html; charset=utf-8", responseHeaders.getFirst("Content-Type"));
        assertTrue(responseBody.toString(StandardCharsets.UTF_8).contains("<title>Hangman</title>"));
    }

    @Test
    void servesCssWithAStylesheetContentType() throws IOException {
        givenRequest("GET", "/styles.css");

        BrowserGameServer.serveFile(exchange);

        verify(exchange).sendResponseHeaders(eq(200), anyLong());
        assertEquals("text/css; charset=utf-8", responseHeaders.getFirst("Content-Type"));
        assertTrue(responseBody.toString(StandardCharsets.UTF_8).contains(".game-card")
                || responseBody.toString(StandardCharsets.UTF_8).contains(".game-heading"));
    }

    @Test
    void rejectsRequestsForFilesOutsideTheWebFolder() throws IOException {
        givenRequest("GET", "/../Readme.md");

        BrowserGameServer.serveFile(exchange);

        verify(exchange).sendResponseHeaders(403, -1);
        verify(exchange).close();
    }

    @Test
    void returnsNotFoundForMissingFiles() throws IOException {
        givenRequest("GET", "/missing.js");

        BrowserGameServer.serveFile(exchange);

        verify(exchange).sendResponseHeaders(404, -1);
        verify(exchange).close();
    }

    @Test
    void rejectsMethodsOtherThanGet() throws IOException {
        givenRequest("POST", "/");

        BrowserGameServer.serveFile(exchange);

        verify(exchange).sendResponseHeaders(405, -1);
        verify(exchange).close();
        assertEquals("GET", responseHeaders.getFirst("Allow"));
    }

    @Test
    void mapsJavaScriptFilesToJavaScriptContentType() {
        assertEquals("text/javascript; charset=utf-8", BrowserGameServer.contentType(Path.of("game.js")));
    }

    @Test
    void mapsAllSupportedAndUnknownFileTypes() {
        assertEquals("text/html; charset=utf-8", BrowserGameServer.contentType(Path.of("index.HTML")));
        assertEquals("text/css; charset=utf-8", BrowserGameServer.contentType(Path.of("styles.css")));
        assertEquals("image/svg+xml", BrowserGameServer.contentType(Path.of("gallows.svg")));
        assertEquals("image/png", BrowserGameServer.contentType(Path.of("image.png")));
        assertEquals("application/octet-stream", BrowserGameServer.contentType(Path.of("file.bin")));
    }

    private void givenRequest(String method, String path) {
        when(exchange.getRequestMethod()).thenReturn(method);
        when(exchange.getRequestURI()).thenReturn(URI.create(path));
    }
}
