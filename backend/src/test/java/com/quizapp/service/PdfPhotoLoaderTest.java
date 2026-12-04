package com.quizapp.service;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PdfPhotoLoaderTest {

    private final PdfPhotoLoader loader = new PdfPhotoLoader();
    private HttpServer server;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        ByteArrayOutputStream jpg = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(30, 20, BufferedImage.TYPE_INT_RGB), "jpg", jpg);
        serve("/photo.jpg", jpg.toByteArray());
        serve("/page.html", "<html>not a picture</html>".getBytes(StandardCharsets.UTF_8));
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void serve(String path, byte[] body) {
        server.createContext(path, exchange -> {
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }

    private String url(String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }

    @Test
    void passesAPictureOnAsPng() throws Exception {
        byte[] png = loader.loadAsPng(url("/photo.jpg"));

        assertEquals((byte) 0x89, png[0]);
        assertEquals('P', png[1]);
        assertEquals(30, ImageIO.read(new ByteArrayInputStream(png)).getWidth());
    }

    @Test
    void refusesAnythingThatIsNotAPicture() {
        assertThrows(IOException.class, () -> loader.loadAsPng(url("/page.html")));
        assertThrows(IOException.class, () -> loader.loadAsPng("file:///etc/hosts"));
    }
}
