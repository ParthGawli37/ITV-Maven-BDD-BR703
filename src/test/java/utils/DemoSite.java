package utils;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;

/**
 * Serves the pages in the demo-site resources folder on this computer, so the tests
 * keep working when a public website changes or there is no internet connection.
 */
public final class DemoSite {

    private static String url;

    private DemoSite() {
    }

    /** Starts the site on first use and returns its address, without a trailing slash. */
    public static synchronized String url() {
        if (url == null) {
            // A server started from a daemon thread does not keep Java running at the end.
            Thread starter = new Thread(DemoSite::start, "demo-site");
            starter.setDaemon(true);
            starter.start();
            try {
                starter.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            if (url == null) {
                throw new IllegalStateException("The demo site could not start");
            }
        }
        return url;
    }

    private static void start() {
        try {
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
            server.createContext("/", DemoSite::serve);
            server.start();
            url = "http://127.0.0.1:" + server.getAddress().getPort();
        } catch (IOException e) {
            throw new IllegalStateException("The demo site could not start", e);
        }
    }

    private static void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String page = path.matches("(/[A-Za-z0-9_-]+)+") ? path : "/index";
        try (exchange; InputStream found = open(page)) {
            byte[] body = found.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
        }
    }

    /** An address without a page of its own gets the start page. */
    private static InputStream open(String page) {
        InputStream found = DemoSite.class.getResourceAsStream("/demo-site" + page + ".html");
        return found != null ? found : DemoSite.class.getResourceAsStream("/demo-site/index.html");
    }
}
