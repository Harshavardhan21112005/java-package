package com.pms.dao;

import com.pms.db.Database;
import com.pms.model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDao {

    public List<Task> byProject(int projectId) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT task_id,project_id,assigned_to,title,description,status_id,due_date,tags " +
                "FROM tasks WHERE project_id=? ORDER BY task_id";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, projectId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Task(
                            rs.getInt(1),
                            rs.getInt(2),
                            (Integer) rs.getObject(3),
                            rs.getString(4),
                            rs.getString(5),
                            rs.getInt(6),
                            rs.getString(7),
                            rs.getString(8)  // tags
                    ));
                }
            }

        } catch (SQLException e) { e.printStackTrace(); }

        return list;
    }

    public int create(int projectId, String title, String description, int statusId, String due, String tags) {
        String sql = "INSERT INTO tasks(project_id,title,description,status_id,due_date,tags) VALUES (?,?,?,?,?,?)";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, projectId);
            ps.setString(2, title);
            ps.setString(3, description);
            ps.setInt(4, statusId);
            ps.setString(5, due);
            ps.setString(6, tags);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }

        } catch (SQLException e) { e.printStackTrace(); }

        return -1;
    }

    public void updateStatus(int taskId, int statusId) {
        String sql = "UPDATE tasks SET status_id=? WHERE task_id=?";

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, statusId);
            ps.setInt(2, taskId);
            ps.executeUpdate();

        } catch (SQLException e) { e.printStackTrace(); }
    }
}
