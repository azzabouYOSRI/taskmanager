package com.systemos.service;

import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ApiPortFileWriter implements ApplicationListener<WebServerInitializedEvent> {
    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        if (event.getApplicationContext().getServerNamespace() != null) return;
        try {
            Path portFile = Path.of("data", "systemos.port");
            Files.createDirectories(portFile.getParent());
            Files.writeString(portFile, Integer.toString(event.getWebServer().getPort()));
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to write the selected API port", exception);
        }
    }
}
