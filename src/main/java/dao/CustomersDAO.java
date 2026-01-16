/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import com.ckid.ConnectDB;
import java.math.BigDecimal;
import java.math.RoundingMode;
import model.Customers;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CustomersDAO {

    private Connection getConnection() {
        return new ConnectDB().getConnect();
    }

    public List<Customers> getAll() {
        List<Customers> list = new ArrayList<>();

        String sql = "SELECT * FROM customers";

        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Customers c = new Customers(
                        rs.getInt("customer_id"),
                        rs.getString("full_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getInt("points"),
                        rs.getTimestamp("register_date").toLocalDateTime()
                );
                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean insert(Customers c) {
        String sql = "INSERT INTO customers(full_name,phone,email,points,register_date) VALUES (?,?,?,?,?)";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.setInt(4, c.getPoints());
            ps.setTimestamp(5, Timestamp.valueOf(c.getRegisterDate()));

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Customers c) {
        String sql = "UPDATE customers SET full_name=?, phone=?, email=?, points=? WHERE customer_id=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, c.getPhone());
            ps.setString(3, c.getEmail());
            ps.setInt(4, c.getPoints());
            ps.setInt(5, c.getId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Customers findByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }

        String sql = "SELECT * FROM customers WHERE phone = ? LIMIT 1";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("register_date");
                    LocalDateTime reg = (ts != null) ? ts.toLocalDateTime() : null;

                    return new Customers(
                            rs.getInt("customer_id"),
                            rs.getString("full_name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getInt("points"),
                            reg
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean existsByPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }

        String sql = "SELECT 1 FROM customers WHERE phone = ? LIMIT 1";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    
    public  boolean existsByPhoneExceptId(String phone, int customerId) {
        String sql = "SELECT 1 FROM customers WHERE phone = ? AND customer_id <> ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, phone);
            ps.setInt(2, customerId);

            return ps.executeQuery().next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public int upsertAndAddPointsByPhone(String phone, BigDecimal total) {
    if (phone == null || phone.isBlank()) return 0;

    
    int pointsEarned = total
            .divide(new BigDecimal("10000"), 0, RoundingMode.FLOOR)
            .intValue();

    if (pointsEarned <= 0) pointsEarned = 0;

    String sql =
        "INSERT INTO customers(full_name, phone, email, points, register_date) " +
        "VALUES(?, ?, ?, ?, ?) " +
        "ON DUPLICATE KEY UPDATE points = points + VALUES(points)";

    try (Connection con = getConnection();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, "Guest");                 
        ps.setString(2, phone.trim());
        ps.setString(3, null);                    
        ps.setInt(4, pointsEarned);               
        ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

        ps.executeUpdate();

        
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) return keys.getInt(1);
        }

        
        Customers c = findByPhone(phone.trim());
        return (c != null) ? c.getId() : 0;

    } catch (Exception e) {
        e.printStackTrace();
        return 0;
    }
}

}
