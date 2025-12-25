package dao;

import com.ckid.ConnectDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Order;

public class OrderDAO {

    private Connection getConnection() {
        ConnectDB connect = new ConnectDB();
        return connect.getConnect();
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        int orderId = rs.getInt("order_id");
        int customerId = rs.getInt("customer_id");
        String employeeId = rs.getString("employee_id");

        Timestamp ts = rs.getTimestamp("order_date");
        LocalDateTime orderDate = (ts != null) ? ts.toLocalDateTime() : null;

        float totalAmount = rs.getFloat("total_amount");
        String paymentMethod = rs.getString("payment_method");
        String voucherCode = rs.getString("voucher_code");
        int discountValue = rs.getInt("discount_value");

        return new Order(orderId, customerId, employeeId, orderDate, totalAmount, paymentMethod, voucherCode, discountValue);
    }

    /** Lấy tất cả orders */
    public ObservableList<Order> findAll() {
        ObservableList<Order> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM orders ORDER BY order_id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lọc orders theo 1 ngày (DatePicker chọn ngày) */
    public ObservableList<Order> findByDate(LocalDate date) {
        if (date == null) return findAll();

        ObservableList<Order> list = FXCollections.observableArrayList();

        // Lọc theo khoảng [date 00:00:00, date+1 00:00:00)
        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        String sql = "SELECT * FROM orders WHERE order_date >= ? AND order_date < ? ORDER BY order_id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(from));
            ps.setTimestamp(2, Timestamp.valueOf(to));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Đếm tổng số orders (phục vụ label tổng) */
    public int countAll() {
        String sql = "SELECT COUNT(*) AS total FROM orders";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /** Đếm theo ngày */
    public int countByDate(LocalDate date) {
        if (date == null) return countAll();

        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to = date.plusDays(1).atStartOfDay();

        String sql = "SELECT COUNT(*) AS total FROM orders WHERE order_date >= ? AND order_date < ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(from));
            ps.setTimestamp(2, Timestamp.valueOf(to));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
