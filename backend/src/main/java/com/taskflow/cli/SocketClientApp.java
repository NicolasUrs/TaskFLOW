package com.taskflow.cli;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Scanner;

public class SocketClientApp {

    public static void main(String[] args) throws Exception {
        String host = "127.0.0.1";
        int port = 9090;

        try (Scanner sc = new Scanner(System.in);
             SocketClient client = new SocketClient(host, port)) {

            Scene scene = Scene.LOGIN;
            String email = null;
            String role = null;

            while (true) {
                switch (scene) {
                    case LOGIN -> {
                        System.out.println("=== LOGIN SCENE ===");
                        System.out.print("Email: ");
                        String e = sc.nextLine().trim();
                        System.out.print("Password: ");
                        String p = sc.nextLine().trim();

                        String resp = client.sendAndReadOneLine("LOGIN " + e + " " + p);
                        System.out.println(resp);

                        if (resp.startsWith("OK logged in role=")) {
                            email = e;
                            role = resp.substring("OK logged in role=".length()).trim();
                            scene = "ADMIN".equalsIgnoreCase(role) ? Scene.ADMIN_MENU : Scene.USER_MENU;
                        }
                    }

                    case USER_MENU -> {
                        System.out.println("\n=== USER MENU SCENE (" + email + ") ===");
                        System.out.println("1) List appointments");
                        System.out.println("2) Create appointment");
                        System.out.println("3) Update appointment");
                        System.out.println("4) Delete appointment");
                        System.out.println("5) Logout");
                        System.out.println("0) Exit");
                        System.out.print("> ");
                        String choice = sc.nextLine().trim();

                        if ("0".equals(choice)) return;

                        switch (choice) {
                            case "1" -> listAppointments(client);
                            case "2" -> createAppointment(client, sc);
                            case "3" -> updateAppointment(client, sc);
                            case "4" -> deleteAppointment(client, sc);
                            case "5" -> {
                                System.out.println(client.sendAndReadOneLine("LOGOUT"));
                                scene = Scene.LOGIN;
                            }
                            default -> System.out.println("Invalid option.");
                        }
                    }

                    case ADMIN_MENU -> {
                        System.out.println("\n=== ADMIN MENU SCENE (" + email + ") ===");
                        System.out.println("1) List all appointments");
                        System.out.println("2) Create appointment (as admin user)");
                        System.out.println("3) Update appointment");
                        System.out.println("4) Delete appointment");
                        System.out.println("5) Logout");
                        System.out.println("0) Exit");
                        System.out.print("> ");
                        String choice = sc.nextLine().trim();

                        if ("0".equals(choice)) return;

                        switch (choice) {
                            case "1" -> listAppointments(client);
                            case "2" -> createAppointment(client, sc);
                            case "3" -> updateAppointment(client, sc);
                            case "4" -> deleteAppointment(client, sc);
                            case "5" -> {
                                System.out.println(client.sendAndReadOneLine("LOGOUT"));
                                scene = Scene.LOGIN;
                            }
                            default -> System.out.println("Invalid option.");
                        }
                    }
                }
            }
        }
    }

    private static void listAppointments(SocketClient client) throws IOException {
        String header = client.sendAndReadOneLine("APPT_LIST");
        System.out.println(header);

        int count = parseCount(header);
        for (int i = 0; i < count; i++) {
            String line = client.reader().readLine();
            if (line == null) break;
            System.out.println(line);
        }
    }

    private static int parseCount(String header) {
        try {
            int idx = header.indexOf("count=");
            if (idx < 0) return 0;
            return Integer.parseInt(header.substring(idx + 6).trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private static void createAppointment(SocketClient client, Scanner sc) throws IOException {
        System.out.print("Service (no spaces): ");
        String service = sc.nextLine().trim();
        System.out.print("DateTime (yyyy-MM-ddTHH:mm, future): ");
        String dt = sc.nextLine().trim();

        try {
            LocalDateTime.parse(dt);
        } catch (Exception e) {
            System.out.println("Invalid datetime format.");
            return;
        }

        System.out.println(client.sendAndReadOneLine("APPT_CREATE " + service + " " + dt));
    }

    private static void updateAppointment(SocketClient client, Scanner sc) throws IOException {
        System.out.print("Appointment ID: ");
        String id = sc.nextLine().trim();
        System.out.print("New DateTime (yyyy-MM-ddTHH:mm, future): ");
        String dt = sc.nextLine().trim();

        try {
            LocalDateTime.parse(dt);
        } catch (Exception e) {
            System.out.println("Invalid datetime format.");
            return;
        }

        System.out.println(client.sendAndReadOneLine("APPT_UPDATE " + id + " " + dt));
    }

    private static void deleteAppointment(SocketClient client, Scanner sc) throws IOException {
        System.out.print("Appointment ID: ");
        String id = sc.nextLine().trim();
        System.out.println(client.sendAndReadOneLine("APPT_DELETE " + id));
    }
}
