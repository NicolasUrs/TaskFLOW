package com.taskflow.socket;

import com.taskflow.service.AppointmentService;
import com.taskflow.service.UserService;
import org.springframework.stereotype.Component;

import java.net.Socket;

@Component
public class ClientHandlerFactory {

    private final UserService userService;
    private final AppointmentService appointmentService;

    public ClientHandlerFactory(UserService userService, AppointmentService appointmentService) {
        this.userService = userService;
        this.appointmentService = appointmentService;
    }

    public Runnable create(Socket client) {
        return new ClientHandler(client, userService, appointmentService);
    }
}
