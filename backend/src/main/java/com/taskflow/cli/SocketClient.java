package com.taskflow.cli;

import java.io.*;
import java.net.Socket;

public class SocketClient implements Closeable {

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    public SocketClient(String host, int port) throws IOException {
        this.socket = new Socket(host, port);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true);

        for (int i = 0; i < 7; i++) {
            String line = in.readLine();
            if (line == null) break;
        }
    }

    public String sendAndReadOneLine(String command) throws IOException {
        out.println(command);
        String resp = in.readLine();
        return resp == null ? "" : resp;
    }

    public BufferedReader reader() {
        return in;
    }

    @Override
    public void close() throws IOException {
        try {
            out.println("QUIT");
            in.readLine();
        } catch (Exception ignored) { }
        socket.close();
    }
}
