/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;



import com.ckid.ConnectDB;
import com.ckid.IngredientsController;
import model.NotiItem;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    private Connection getConnection() throws SQLException {
        return new ConnectDB().getConnect();
    }

    public void insert(String eventType, String title, String content, String refId) {
        String sql = "INSERT INTO notification (event_type, title, content, ref_id) " +
                 "VALUES (?, ?, ?, ?)";
        
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, eventType);
            ps.setString(2, title);
            ps.setString(3, content);
            ps.setString(4, refId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int countUnread() {
        String sql = "SELECT COUNT(*) FROM notification WHERE is_read = 0";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public void markRead(long id) {
        String sql = "UPDATE notification SET is_read = 1 WHERE id = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void markAllRead() {
        String sql = "UPDATE notification SET is_read = 1 WHERE is_read = 0";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<NotiItem> getLatest(int limit) {
        List<NotiItem> list = new ArrayList<>();
        String sql = "SELECT id, title, content, created_at, is_read " +
                 "FROM notification " +
                 "ORDER BY created_at DESC " +
                 "LIMIT ?";

        

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new NotiItem(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getTimestamp("created_at").toLocalDateTime(),
                        rs.getInt("is_read") == 1
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}

