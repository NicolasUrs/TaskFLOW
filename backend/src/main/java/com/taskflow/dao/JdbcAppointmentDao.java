package com.taskflow.dao;

import com.taskflow.dao.mapper.AppointmentRowMapper;
import com.taskflow.model.Appointment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcAppointmentDao implements AppointmentDao {

    private final JdbcTemplate jdbc;

    public JdbcAppointmentDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void create(Appointment a) {
        String sql = """
        INSERT INTO appointments
        (id, user_id, service_type_id, service_name, date_time, created_by)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

        Integer userId = a.getUser() == null ? null : a.getUser().getId();

        Integer serviceTypeId = null;
        if (a.getServiceType() != null && a.getServiceType().getId() > 0) {
            serviceTypeId = a.getServiceType().getId();
        }

        jdbc.update(sql,
                a.getId(),
                userId,
                serviceTypeId,
                a.getService(),
                Timestamp.valueOf(a.getDateTime()),
                a.getCreatedBy()
        );
    }

    @Override
    public Optional<Appointment> findById(String id) {
        List<Appointment> r = jdbc.query(
                "SELECT a.*, u.id AS u_id, u.name AS u_name, u.email AS u_email, u.role AS u_role " +
                        "FROM appointments a JOIN users u ON a.user_id = u.id WHERE a.id = ?",
                new AppointmentRowMapper(),
                id
        );
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public List<Appointment> findAll() {
        return jdbc.query(
                "SELECT a.*, u.id AS u_id, u.name AS u_name, u.email AS u_email, u.role AS u_role " +
                        "FROM appointments a JOIN users u ON a.user_id = u.id",
                new AppointmentRowMapper()
        );
    }

    @Override
    public List<Appointment> findByUserEmail(String email) {
        return jdbc.query(
                "SELECT a.*, u.id AS u_id, u.name AS u_name, u.email AS u_email, u.role AS u_role " +
                        "FROM appointments a JOIN users u ON a.user_id = u.id WHERE u.email = ?",
                new AppointmentRowMapper(),
                email
        );
    }

    @Override
    public boolean deleteById(String id) {
        return jdbc.update("DELETE FROM appointments WHERE id = ?", id) > 0;
    }

    @Override
    public boolean updateDateTime(String id, LocalDateTime newDateTime) {
        return jdbc.update("UPDATE appointments SET date_time = ? WHERE id = ?",
                Timestamp.valueOf(newDateTime),
                id) > 0;
    }

    @Override
    public void markReminder12hSent(String id) {
        jdbc.update("UPDATE appointments SET reminder_12h_sent = TRUE WHERE id = ?", id);
    }

    @Override
    public void markReminderNowSent(String id) {
        jdbc.update("UPDATE appointments SET reminder_now_sent = TRUE WHERE id = ?", id);
    }

    @Override
    public int deleteExpiredAppointments() {
        String sql = "DELETE FROM appointments WHERE date_time < NOW()";
        return jdbc.update(sql);
    }
}
