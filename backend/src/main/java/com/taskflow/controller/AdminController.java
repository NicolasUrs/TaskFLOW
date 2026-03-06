package com.taskflow.controller;

import com.taskflow.model.User;
import com.taskflow.service.AppointmentService;
import com.taskflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private AppointmentService appointmentService;

    @PostMapping("/reload")
    public ResponseEntity<ReloadResponse> reloadData() {
        ReloadResponse resp = new ReloadResponse(
                userService.getAllUsers(),
                appointmentService.getAllAppointments()
        );
        return ResponseEntity.ok(resp);
    }

    public static class ReloadResponse {
        public List<User> users;
        public List<?> appointments;

        public ReloadResponse(List<User> users, List<?> appointments) {
            this.users = users;
            this.appointments = appointments;
        }
    }
}
