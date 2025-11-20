package com.taskflow.service;

import com.taskflow.exceptions.InvalidAppointmentException;
import com.taskflow.exceptions.NotFoundException;
import com.taskflow.model.Appointment;
import com.taskflow.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AppointmentService {

    private final DataStorage storage;

    //at least 2 collections
    private final List<Appointment> appointments;
    private final Map<String, Appointment> appointmentMap;

    public AppointmentService(DataStorage storage) {
        this.storage = storage;

        this.appointments = new ArrayList<>(storage.loadAppointments());
        this.appointmentMap = new HashMap<>();

        for (Appointment a : appointments) {
            if (a.getId() != null) {
                appointmentMap.put(a.getId(), a);
            }
        }
    }

    // ADD appointment
    public void addAppointment(Appointment appointment, String userEmail) {

        if (appointment == null)
            throw new InvalidAppointmentException("Appointment object cannot be null!");

        if (appointment.getUser() == null)
            throw new InvalidAppointmentException("Appointment must have a user!");

        if (appointment.getUser().getEmail() == null
                || appointment.getUser().getEmail().isBlank())
            throw new InvalidAppointmentException("Appointment must have a valid user email!");

        if (appointment.getService() == null || appointment.getService().isBlank())
            throw new InvalidAppointmentException("Service cannot be empty!");

        if (appointment.getDateTime() == null)
            throw new InvalidAppointmentException("Appointment must have a valid dateTime!");

        if (appointment.getDateTime().isBefore(LocalDateTime.now()))
            throw new InvalidAppointmentException("Appointment dateTime must be in the future!");

        // generăm ID + creat de
        String id = UUID.randomUUID().toString();
        appointment.setId(id);
        appointment.setCreatedBy(userEmail);

        appointments.add(appointment);
        appointmentMap.put(id, appointment);

        storage.saveAppointments(appointments);

        System.out.println("✔ Added appointment for " + userEmail + " with ID " + id);
    }


    // DELETE (user își șterge propria programare, admin poate șterge orice)
    public void deleteAppointment(String id, String email, String role) {
        Appointment a = appointmentMap.get(id);

        if (a == null) {
            throw new NotFoundException("Appointment not found: " + id);
        }

        boolean isOwner = a.getUser() != null
                && email.equalsIgnoreCase(a.getUser().getEmail());
        boolean isAdmin = "ADMIN".equals(role);

        if (!isOwner && !isAdmin) {
            throw new InvalidAppointmentException("You do not have permission to delete this appointment!");
        }

        appointments.remove(a);
        appointmentMap.remove(id);

        storage.saveAppointments(appointments);
        System.out.println("Deleted appointment with ID " + id + " by user " + email);
    }

    // DELETE all appointments when user is deleted
    public void deleteAppointmentsByUser(String email) {
        appointments.removeIf(a -> email.equalsIgnoreCase(a.getCreatedBy()));
        appointmentMap.entrySet().removeIf(e -> email.equalsIgnoreCase(e.getValue().getCreatedBy()));

        storage.saveAppointments(appointments);
        System.out.println("Deleted all appointments for user " + email);
    }

    // UPDATE appointment date/time
    public void updateAppointment(String id, LocalDateTime newDateTime, String email, String role) {

        if (id == null || id.isBlank())
            throw new InvalidAppointmentException("ID cannot be null or empty!");

        if (newDateTime == null)
            throw new InvalidAppointmentException("New dateTime cannot be null!");

        if (newDateTime.isBefore(LocalDateTime.now()))
            throw new InvalidAppointmentException("New dateTime must be in the future!");

        Appointment a = appointmentMap.get(id);

        if (a == null)
            throw new NotFoundException("Appointment not found: " + id);

        boolean isOwner = a.getUser() != null
                && email.equalsIgnoreCase(a.getUser().getEmail());
        boolean isAdmin = "ADMIN".equals(role);

        if (!isOwner && !isAdmin)
            throw new InvalidAppointmentException("You do not have permission to update this appointment!");

        a.setDateTime(newDateTime);
        storage.saveAppointments(appointments);

        System.out.println("✔ Appointment updated by " + email + " (ID: " + id + ")");
    }


    // pentru ReminderService & admin
    public List<Appointment> getAllAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    // pentru Dashboard-ul tău (user / admin)
    public List<Appointment> getAppointmentsForRole(String email, String role) {
        if ("ADMIN".equals(role)) {
            return getAllAppointments();
        }

        return appointments.stream()
                .filter(a -> a.getUser() != null
                        && a.getUser().getEmail().equalsIgnoreCase(email))
                .toList();
    }

    // Reload din fișier – dacă vrei să re-sync cu JSON-ul
    public void reloadFromFile() {
        appointments.clear();
        appointments.addAll(storage.loadAppointments());

        appointmentMap.clear();
        for (Appointment a : appointments) {
            if (a.getId() != null) {
                appointmentMap.put(a.getId(), a);
            }
        }
        System.out.println("Reloaded appointments from file.");
    }
}
