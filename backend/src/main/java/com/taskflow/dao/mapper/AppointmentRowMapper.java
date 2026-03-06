package com.taskflow.dao.mapper;

import com.taskflow.model.Appointment;
import com.taskflow.model.ServiceType;
import com.taskflow.model.User;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AppointmentRowMapper implements RowMapper<Appointment> {
    @Override
    public Appointment mapRow(ResultSet rs, int rowNum) throws SQLException {

        Appointment a = new Appointment();
        a.setId(rs.getString("id"));

        Timestamp ts = rs.getTimestamp("date_time");
        a.setDateTime(ts == null ? null : ts.toLocalDateTime());

        a.setCreatedBy(rs.getString("created_by"));
        a.setService(rs.getString("service_name"));

        User u = new User();
        u.setId(rs.getInt("u_id"));
        u.setName(rs.getString("u_name"));
        u.setEmail(rs.getString("u_email"));
        u.setRole(rs.getString("u_role"));
        a.setUser(u);

        int stId = rs.getInt("service_type_id");
        if (!rs.wasNull()) {
            ServiceType st = new ServiceType();
            st.setId(stId);
            a.setServiceType(st);
        }

        return a;
    }
}
