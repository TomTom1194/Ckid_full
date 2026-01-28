/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java
 */
package dao;

import com.ckid.ConnectDB;
import model.Voucher;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VoucherDAO {

    private Connection getConnection() {
        return new ConnectDB().getConnect();
    }

    // ===== GET ALL =====
    public List<Voucher> getAll() {
        List<Voucher> list = new ArrayList<>();
        String sql = "SELECT * FROM voucher";

        try (Connection con = getConnection(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Voucher v = new Voucher(
                        rs.getInt("voucher_id"),
                        rs.getString("code"),
                        rs.getString("description"),
                        rs.getString("discount_type"),
                        rs.getBigDecimal("discount_value"),
                        rs.getBigDecimal("min_order_value"),
                        rs.getTimestamp("start_date").toLocalDateTime(),
                        rs.getTimestamp("end_date").toLocalDateTime()
                );
                list.add(v);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===== CHECK CODE (ADD) =====
    public boolean existsByCode(String code) {
        String sql = "SELECT 1 FROM voucher WHERE code = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, code);
            return ps.executeQuery().next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== CHECK CODE (EDIT) =====
    public boolean existsByCodeExceptId(String code, int voucherId) {
        String sql = "SELECT 1 FROM voucher WHERE code = ? AND voucher_id <> ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, code);
            ps.setInt(2, voucherId);
            return ps.executeQuery().next();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== INSERT =====
    public boolean insert(Voucher v) {
        String sql = "INSERT INTO voucher "
                + "(code, description, discount_type, discount_value, min_order_value, start_date, end_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, v.getCode());
            ps.setString(2, v.getDescription());
            ps.setString(3, v.getDiscountType());
            ps.setBigDecimal(4, v.getDiscountValue());
            ps.setBigDecimal(5, v.getMinOrderValue());
            ps.setTimestamp(6, Timestamp.valueOf(v.getStartDate()));
            ps.setTimestamp(7, Timestamp.valueOf(v.getEndDate()));

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("❌ INSERT VOUCHER ERROR");
            System.out.println(e.getMessage());   // ← CỰC QUAN TRỌNG
            e.printStackTrace();
        }
        return false;
    }

    // ===== UPDATE =====
    public boolean update(Voucher v) {
        String sql = "UPDATE voucher SET "
                + "code = ?, "
                + "description = ?, "
                + "discount_type = ?, "
                + "discount_value = ?, "
                + "min_order_value = ?, "
                + "start_date = ?, "
                + "end_date = ? "
                + "WHERE voucher_id = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, v.getCode());
            ps.setString(2, v.getDescription());
            ps.setString(3, v.getDiscountType());
            ps.setBigDecimal(4, v.getDiscountValue());
            ps.setBigDecimal(5, v.getMinOrderValue());
            ps.setTimestamp(6, Timestamp.valueOf(v.getStartDate()));
            ps.setTimestamp(7, Timestamp.valueOf(v.getEndDate()));
            ps.setInt(8, v.getId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== DELETE =====
    public boolean delete(int voucherId) {
        String sql = "DELETE FROM voucher WHERE voucher_id = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, voucherId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Voucher findById(int id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Voucher searchVoucherByCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        
        

        String sql
                = "SELECT voucher_id, code, description, discount_type, discount_value, "
                + "       min_order_value, start_date, end_date "
                + "FROM voucher "
                + "WHERE code = ? "
                + "  AND (start_date IS NULL OR start_date <= NOW()) "
                + "  AND (end_date   IS NULL OR end_date   >= NOW()) "
                + "LIMIT 1";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, code.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                Timestamp tsStart = rs.getTimestamp("start_date");
                Timestamp tsEnd = rs.getTimestamp("end_date");

                LocalDateTime start = (tsStart == null) ? null : tsStart.toLocalDateTime();
                LocalDateTime end = (tsEnd == null) ? null : tsEnd.toLocalDateTime();

                return new Voucher(
                        rs.getInt("voucher_id"),
                        rs.getString("code"),
                        rs.getString("description"),
                        rs.getString("discount_type"),
                        rs.getBigDecimal("discount_value"),
                        rs.getBigDecimal("min_order_value"),
                        start,
                        end
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
