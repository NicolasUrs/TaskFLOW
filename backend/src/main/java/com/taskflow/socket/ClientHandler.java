package com.taskflow.socket;

import com.taskflow.model.Appointment;
import com.taskflow.model.User;
import com.taskflow.service.AppointmentService;
import com.taskflow.service.UserService;

import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ClientHandler implements Runnable {

    private final Socket client;
    private final UserService userService;
    private final AppointmentService appointmentService;

    private User loggedInUser;

    public ClientHandler(Socket client, UserService userService, AppointmentService appointmentService) {
        this.client = client;
        this.userService = userService;
        this.appointmentService = appointmentService;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(client.getOutputStream())), true)
        ) {
            out.println("WELCOME TaskFlow Socket Server");
            out.println("Commands:");
            out.println("  LOGIN <email> <password> | ME | LOGOUT | QUIT");
            out.println("  APPT_LIST");
            out.println("  APPT_CREATE <service> <yyyy-MM-ddTHH:mm>");
            out.println("  APPT_UPDATE <id> <yyyy-MM-ddTHH:mm>");
            out.println("  APPT_DELETE <id>");

            String line;
            while ((line = in.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    out.println("ERR empty command");
                    continue;
                }

                String[] parts = line.split("\\s+");
                String cmd = parts[0].toUpperCase();

                try {
                    switch (cmd) {
                        case "LOGIN" -> handleLogin(parts, out);
                        case "ME" -> handleMe(out);
                        case "LOGOUT" -> {
                            loggedInUser = null;
                            out.println("OK logged out");
                        }
                        case "APPT_LIST" -> handleApptList(out);
                        case "APPT_CREATE" -> handleApptCreate(parts, out);
                        case "APPT_UPDATE" -> handleApptUpdate(parts, out);
                        case "APPT_DELETE" -> handleApptDelete(parts, out);
                        case "QUIT" -> {
                            out.println("OK Bye");
                            return;
                        }
                        default -> out.println("ERR unknown command");
                    }
                } catch (Exception ex) {
                    out.println("ERR " + ex.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("[SOCKET] Client error: " + e.getMessage());
        } finally {
            try { client.close(); } catch (IOException ignored) {}
            System.out.println("[SOCKET] Client disconnected.");
        }
    }

    private void requireLogin() {
        if (loggedInUser == null) {
            throw new IllegalStateException("not logged in");
        }
    }

    private void handleLogin(String[] parts, PrintWriter out) {
        if (parts.length < 3) {
            out.println("ERR usage: LOGIN <email> <password>");
            return;
        }
        String email = parts[1];
        String password = parts[2];

        userService.login(email, password);

        User u = userService.findByEmail(email);
        if (u == null) {
            out.println("ERR user not found");
            return;
        }

        loggedInUser = u;
        out.println("OK logged in role=" + u.getRole());
    }

    private void handleMe(PrintWriter out) {
        requireLogin();
        out.println("OK email=" + loggedInUser.getEmail() + " role=" + loggedInUser.getRole());
    }

    private void handleApptList(PrintWriter out) {
        requireLogin();
        List<Appointment> list = appointmentService.getAppointmentsForRole(
                loggedInUser.getEmail(),
                loggedInUser.getRole()
        );

        out.println("OK count=" + list.size());
        for (Appointment a : list) {
            String userEmail = (a.getUser() != null ? a.getUser().getEmail() : "null");
            out.println("APPT id=" + a.getId()
                    + " service=" + a.getService()
                    + " dateTime=" + a.getDateTime()
                    + " user=" + userEmail
                    + " createdBy=" + a.getCreatedBy());
        }
    }

    private void handleApptCreate(String[] parts, PrintWriter out) {
        requireLogin();
        if (parts.length < 3) {
            out.println("ERR usage: APPT_CREATE <service> <yyyy-MM-ddTHH:mm>");
            return;
        }

        String service = parts[1];
        String dtRaw = parts[2];

        LocalDateTime dt;
        try {
            dt = LocalDateTime.parse(dtRaw);
        } catch (DateTimeParseException e) {
            out.println("ERR invalid datetime format, expected yyyy-MM-ddTHH:mm");
            return;
        }

        Appointment a = new Appointment();
        a.setService(service);
        a.setDateTime(dt);

        User u = new User();
        u.setEmail(loggedInUser.getEmail());
        a.setUser(u);

        appointmentService.addAppointment(a, loggedInUser.getEmail());
        out.println("OK appointment created");
    }

    private void handleApptUpdate(String[] parts, PrintWriter out) {
        requireLogin();
        if (parts.length < 3) {
            out.println("ERR usage: APPT_UPDATE <id> <yyyy-MM-ddTHH:mm>");
            return;
        }

        String id = parts[1];
        String dtRaw = parts[2];

        LocalDateTime dt;
        try {
            dt = LocalDateTime.parse(dtRaw);
        } catch (DateTimeParseException e) {
            out.println("ERR invalid datetime format, expected yyyy-MM-ddTHH:mm");
            return;
        }

        appointmentService.updateAppointment(id, dt, loggedInUser.getEmail(), loggedInUser.getRole());
        out.println("OK appointment updated");
    }

    private void handleApptDelete(String[] parts, PrintWriter out) {
        requireLogin();
        if (parts.length < 2) {
            out.println("ERR usage: APPT_DELETE <id>");
            return;
        }

        String id = parts[1];
        appointmentService.deleteAppointment(id, loggedInUser.getEmail(), loggedInUser.getRole());
        out.println("OK appointment deleted");
    }
}
