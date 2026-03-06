package com.taskflow.socket;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class TaskflowSocketServer {

    private static final int PORT = 9090;

    private ServerSocket serverSocket;
    private ExecutorService pool;

    private final ClientHandlerFactory handlerFactory;

    public TaskflowSocketServer(ClientHandlerFactory handlerFactory) {
        this.handlerFactory = handlerFactory;
    }

    @PostConstruct
    public void start() {
        pool = Executors.newFixedThreadPool(10);

        Thread serverThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                System.out.println("[SOCKET] Server started on port " + PORT);

                while (!serverSocket.isClosed()) {
                    Socket client = serverSocket.accept();
                    System.out.println("[SOCKET] Client connected: " + client.getInetAddress());
                    pool.submit(handlerFactory.create(client));
                }

            } catch (IOException e) {
                if (serverSocket != null && serverSocket.isClosed()) {
                    System.out.println("[SOCKET] Server socket closed (shutdown).");
                } else {
                    System.err.println("[SOCKET] Server error: " + e.getMessage());
                }
            }
        });

        serverThread.setDaemon(true);
        serverThread.start();
    }

    @PreDestroy
    public void stop() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) { }

        if (pool != null) {
            pool.shutdownNow();
        }

        System.out.println("[SOCKET] Server stopped.");
    }
}
