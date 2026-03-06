package com.taskflow.dao;

import com.taskflow.model.Appointment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentDao {

    void create(Appointment a);

    Optional<Appointment> findById(String id);

    List<Appointment> findAll();

    List<Appointment> findByUserEmail(String email);

    boolean deleteById(String id);

    boolean updateDateTime(String id, LocalDateTime newDateTime);

    void markReminder12hSent(String id);

    void markReminderNowSent(String id);

    int deleteExpiredAppointments();
}
