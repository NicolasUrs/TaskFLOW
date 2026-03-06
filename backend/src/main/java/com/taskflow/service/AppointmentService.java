package com.taskflow.service;

import com.taskflow.dao.AppointmentDao;
import com.taskflow.dao.UserDao;
import com.taskflow.exceptions.InvalidAppointmentException;
import com.taskflow.exceptions.NotFoundException;
import com.taskflow.model.Appointment;
import com.taskflow.model.User;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentDao appointmentDao;
    private final UserDao userDao;

    public AppointmentService(AppointmentDao appointmentDao, UserDao userDao) {
        this.appointmentDao = appointmentDao;
        this.userDao = userDao;
    }

    // ADD appointment
    public void addAppointment(Appointment appointment, String userEmail) {

        if (appointment == null)
            throw new InvalidAppointmentException("Appointment object cannot be null!");

        if (appointment.getUser() == null || appointment.getUser().getEmail() == null
                || appointment.getUser().getEmail().isBlank())
            throw new InvalidAppointmentException("Appointment must have a valid user email!");

        if (appointment.getService() == null || appointment.getService().isBlank())
            throw new InvalidAppointmentException("Service cannot be empty!");

        if (appointment.getDateTime() == null)
            throw new InvalidAppointmentException("Appointment must have a valid dateTime!");

        if (appointment.getDateTime().isBefore(LocalDateTime.now()))
            throw new InvalidAppointmentException("Appointment dateTime must be in the future!");

        //checks for user in db
        User dbUser = userDao.findByEmail(appointment.getUser().getEmail())
                .orElseThrow(() -> new InvalidAppointmentException("User does not exist in DB!"));

        appointment.setUser(dbUser);

        // generate id + creator
        String id = UUID.randomUUID().toString();
        appointment.setId(id);
        appointment.setCreatedBy(userEmail);

        appointmentDao.create(appointment);

        System.out.println("✔ Added appointment for " + userEmail + " with ID " + id);
    }

    //delete
    public void deleteAppointment(String id, String email, String role) {

        Appointment a = appointmentDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found: " + id));

        boolean isOwner = a.getUser() != null && email.equalsIgnoreCase(a.getUser().getEmail());
        boolean isAdmin = "ADMIN".equals(role);

        if (!isOwner && !isAdmin)
            throw new InvalidAppointmentException("You do not have permission to delete this appointment!");

        appointmentDao.deleteById(id);

        System.out.println("Deleted appointment with ID " + id + " by user " + email);
    }

    //delete appointments when user deleted
    public void deleteAppointmentsByUser(String email) {
        List<Appointment> list = appointmentDao.findByUserEmail(email);
        for (Appointment a : list) {
            appointmentDao.deleteById(a.getId());
        }
        System.out.println("Deleted all appointments for user " + email);
    }

    //update appointment
    public void updateAppointment(String id, LocalDateTime newDateTime, String email, String role) {

        if (id == null || id.isBlank())
            throw new InvalidAppointmentException("ID cannot be null or empty!");

        if (newDateTime == null)
            throw new InvalidAppointmentException("New dateTime cannot be null!");

        if (newDateTime.isBefore(LocalDateTime.now()))
            throw new InvalidAppointmentException("New dateTime must be in the future!");

        Appointment a = appointmentDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Appointment not found: " + id));

        boolean isOwner = a.getUser() != null && email.equalsIgnoreCase(a.getUser().getEmail());
        boolean isAdmin = "ADMIN".equals(role);

        if (!isOwner && !isAdmin)
            throw new InvalidAppointmentException("You do not have permission to update this appointment!");

        appointmentDao.updateDateTime(id, newDateTime);

        System.out.println("✔ Appointment updated by " + email + " (ID: " + id + ")");
    }

    //for reminder service + admin
    public List<Appointment> getAllAppointments() {
        return appointmentDao.findAll();
    }

    // for dashboard
    public List<Appointment> getAppointmentsForRole(String email, String role) {
        if ("ADMIN".equals(role)) {
            return appointmentDao.findAll();
        }
        return appointmentDao.findByUserEmail(email);
    }

    @Component
    public class AppointmentCleanupJob {

        private final AppointmentService appointmentService;

        public AppointmentCleanupJob(AppointmentService appointmentService) {
            this.appointmentService = appointmentService;
        }

        @Scheduled(fixedRate = 60_000)
        public void cleanup() {
            int deleted = appointmentService.cleanupExpiredAppointments();
            if (deleted > 0) {
                System.out.println("[Cleanup] Deleted expired appointments: " + deleted);
            }
        }
    }

    public int cleanupExpiredAppointments() {
        return appointmentDao.deleteExpiredAppointments();
    }
}
