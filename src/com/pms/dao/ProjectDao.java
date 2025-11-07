package com.pms.dao;

import com.pms.db.Database;
import com.pms.model.Project;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectDao {

    public List<Project> findAll() {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT project_id,project_name,description,start_date,end_date FROM projects ORDER BY project_id";

        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Project(
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5)
                ));
            }

        } catch (SQLException e) { e.printStackTrace(); }

        return list;
    }

    public void create(String name, String desc) {
        String sql = "INSERT INTO projects(project_name,description) VALUES (?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, desc);
            ps.executeUpdate();
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
