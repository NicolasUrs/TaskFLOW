package com.taskflow.dao;

import com.taskflow.dao.mapper.UserRowMapper;
import com.taskflow.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcUserDao implements UserDao {

    private final JdbcTemplate jdbc;

    public JdbcUserDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public int create(User user) {
        String sql = "INSERT INTO users(name, email, password_hash, role) VALUES(?,?,?,?)";
        KeyHolder kh = new GeneratedKeyHolder();

        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword()); //stores only hashed passwords
            ps.setString(4, user.getRole());
            return ps;
        }, kh);

        Number key = kh.getKey();
        return key == null ? 0 : key.intValue();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        List<User> result = jdbc.query(sql, new UserRowMapper(), email);
        return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
    }

    @Override
    public List<User> findAll() {
        return jdbc.query("SELECT * FROM users", new UserRowMapper());
    }

    @Override
    public boolean deleteByEmail(String email) {
        int rows = jdbc.update("DELETE FROM users WHERE email = ?", email);
        return rows > 0;
    }

    @Override
    public boolean updatePasswordByEmail(String email, String encodedPassword) {
        return jdbc.update("UPDATE users SET password_hash = ? WHERE email = ?", encodedPassword, email) > 0;
    }

}
