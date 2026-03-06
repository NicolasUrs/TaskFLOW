package com.taskflow.service;

import com.taskflow.dao.AppointmentDao;
import com.taskflow.dao.UserDao;
import com.taskflow.exceptions.InvalidAppointmentException;
import com.taskflow.model.Appointment;
import com.taskflow.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AppointmentServiceTests {

    private AppointmentDao appointmentDao;
    private UserDao userDao;
    private AppointmentService service;

    @BeforeEach
    void setup() {
        appointmentDao = mock(AppointmentDao.class);
        userDao = mock(UserDao.class);
        service = new AppointmentService(appointmentDao, userDao);
    }

    @Test
    void addAppointment_valid_insertsIntoDao() {
        User dbUser = new User();
        dbUser.setId(1);
        dbUser.setEmail("admin@taskflow.com");

        when(userDao.findByEmail("admin@taskflow.com")).thenReturn(Optional.of(dbUser));

        Appointment a = new Appointment();
        a.setService("haircut");
        a.setDateTime(LocalDateTime.now().plusDays(1));

        User u = new User();
        u.setEmail("admin@taskflow.com");
        a.setUser(u);

        service.addAppointment(a, "admin@taskflow.com");

        verify(appointmentDao, times(1)).create(any(Appointment.class));
    }

    @Test
    void addAppointment_pastDate_throws() {
        Appointment a = new Appointment();
        a.setService("haircut");
        a.setDateTime(LocalDateTime.now().minusDays(1));

        User u = new User();
        u.setEmail("admin@taskflow.com");
        a.setUser(u);

        assertThrows(InvalidAppointmentException.class,
                () -> service.addAppointment(a, "admin@taskflow.com"));

        verify(appointmentDao, never()).create(any());
    }

    @Test
    void deleteAppointment_notOwnerAndNotAdmin_throws() {
        Appointment existing = new Appointment();
        existing.setId("id-1");

        User owner = new User();
        owner.setEmail("someone@taskflow.com");
        existing.setUser(owner);

        when(appointmentDao.findById("id-1")).thenReturn(Optional.of(existing));

        assertThrows(InvalidAppointmentException.class,
                () -> service.deleteAppointment("id-1", "admin@taskflow.com", "USER"));

        verify(appointmentDao, never()).deleteById(anyString());
    }
}
