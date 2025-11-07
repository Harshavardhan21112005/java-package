package com.pms.dao;

import com.pms.db.Database;
import com.pms.model.User;
import com.pms.util.HashUtil;

import java.sql.*;

public class UserDao {

    public User authenticate(String email, String plainPassword) {
        String sql = "SELECT user_id,name,email,password,role_id FROM users WHERE email=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("password");
                    if (hash.equals(HashUtil.sha256(plainPassword))) {
                        return new User(
                                rs.getInt("user_id"),
                                rs.getString("name"),
                                rs.getString("email"),
                                hash,
                                rs.getInt("role_id")
                        );
                    }
                }
            }

        } catch (SQLException e) { e.printStackTrace(); }

        return null;
    }
}
