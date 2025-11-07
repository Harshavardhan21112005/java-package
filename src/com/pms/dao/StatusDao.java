package com.pms.dao;

import com.pms.db.Database;
import com.pms.model.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StatusDao {

    public List<Status> findAll() {
        List<Status> list = new ArrayList<>();

        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT status_id,status_name FROM status ORDER BY status_id")) {

            while (rs.next()) {
                list.add(new Status(rs.getInt(1), rs.getString(2)));
            }

        } catch (SQLException e) { e.printStackTrace(); }

        return list;
    }
}
