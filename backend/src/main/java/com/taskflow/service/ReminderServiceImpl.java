package com.taskflow.service;

import com.taskflow.model.Appointment;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ReminderServiceImpl implements ReminderService {

    private final AppointmentService appointmentService;

    //For repeated request prevention
    private final Set<String> sentImmediateReminders = new HashSet<>();
    private final Set<String> sentEarlyReminders = new HashSet<>();

    public ReminderServiceImpl(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Override
    public void sendReminder(Appointment appointment) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("HH:mm");
        String timeFormatted = appointment.getDateTime().format(f);

        System.out.println("🔔 Reminder for appointment: " +
                appointment.getService() +
                " | User: " + appointment.getUser().getEmail() +
                " | at: " + timeFormatted);
    }

    @Override
    public void scheduleReminder(Appointment appointment, LocalDateTime time) {
        System.out.println("📅 Reminder booked at: " + time +
                "for: " + appointment.getService());
    }

    @Scheduled(fixedRateString = "${reminder.interval:60000}")
    public void checkAppointments() {

        List<Appointment> all = appointmentService.getAllAppointments();
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);

        for (Appointment a : all) {
            if (a.getDateTime() == null) continue;

            LocalDateTime appointmentTime = a.getDateTime().withSecond(0).withNano(0);

            //Reminder (at exact hour[now])
            if (appointmentTime.equals(now) && !sentImmediateReminders.contains(a.getId())) {
                sendReminder(a);
                sentImmediateReminders.add(a.getId());
            }

            //Reminder with 12h before
            if (appointmentTime.minusHours(12).equals(now) && !sentEarlyReminders.contains(a.getId())) {
                sendReminder(a);
                sentEarlyReminders.add(a.getId());
            }
        }
    }
}
