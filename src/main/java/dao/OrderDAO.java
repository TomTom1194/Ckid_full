package dao;

import com.ckid.Cart_detailController;
import com.ckid.ConnectDB;
import java.math.BigDecimal;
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
        return new ConnectDB().getConnect();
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
        float discountValue = rs.getFloat("discount_value");

        return new Order(orderId, customerId, employeeId, orderDate, totalAmount, paymentMethod, voucherCode, discountValue);
    }

    public ObservableList<Order> findAll() {
        ObservableList<Order> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM orders ORDER BY order_id DESC";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int countAll() {
        String sql = "SELECT COUNT(*) AS total FROM orders";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public ObservableList<Order> findByDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null && toDate == null) {
            return findAll();
        }

        ObservableList<Order> list = FXCollections.observableArrayList();

        StringBuilder sql = new StringBuilder("SELECT * FROM orders WHERE 1=1");
        LocalDateTime from = null;
        LocalDateTime toExclusive = null;

        if (fromDate != null) {
            from = fromDate.atStartOfDay();
            sql.append(" AND order_date >= ?");
        }
        if (toDate != null) {
            toExclusive = toDate.plusDays(1).atStartOfDay(); // inclusive -> exclusive
            sql.append(" AND order_date < ?");
        }

        sql.append(" ORDER BY order_id DESC");

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int idx = 1;
            if (from != null) {
                ps.setTimestamp(idx++, Timestamp.valueOf(from));
            }
            if (toExclusive != null) {
                ps.setTimestamp(idx++, Timestamp.valueOf(toExclusive));
            }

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

    public int countByDateRange(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null && toDate == null) {
            return countAll();
        }

        StringBuilder sql = new StringBuilder("SELECT COUNT(*) AS total FROM orders WHERE 1=1");
        LocalDateTime from = null;
        LocalDateTime toExclusive = null;

        if (fromDate != null) {
            from = fromDate.atStartOfDay();
            sql.append(" AND order_date >= ?");
        }
        if (toDate != null) {
            toExclusive = toDate.plusDays(1).atStartOfDay();
            sql.append(" AND order_date < ?");
        }

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int idx = 1;
            if (from != null) {
                ps.setTimestamp(idx++, Timestamp.valueOf(from));
            }
            if (toExclusive != null) {
                ps.setTimestamp(idx++, Timestamp.valueOf(toExclusive));
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public boolean deleteOrder(int orderId) {
        String deleteItems = "DELETE FROM order_items WHERE order_id = ?";
        String deleteOrder = "DELETE FROM orders WHERE order_id = ?";

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(deleteItems); PreparedStatement ps2 = con.prepareStatement(deleteOrder)) {

                ps1.setInt(1, orderId);
                ps1.executeUpdate();

                ps2.setInt(1, orderId);
                int affected = ps2.executeUpdate();

                con.commit();
                return affected > 0;

            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addOrder(Order o, ObservableList<Cart_detailController.CartItemRow> items) {
        if (o == null || items == null || items.isEmpty()) {
            return false;
        }

        String sqlOrder
                = "INSERT INTO orders "
                + "(customer_id, employee_id, order_date, total_amount, "
                + " payment_method, voucher_code, discount_value) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        String sqlItem
                = "INSERT INTO order_items "
                + "(order_id, product_id, name_product, size, quantity, unit_price) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            int newOrderId;

            
            try (PreparedStatement ps = con.prepareStatement(sqlOrder, java.sql.Statement.RETURN_GENERATED_KEYS)) {

                
                if (o.getCustomer_id() <= 0) {
                    ps.setNull(1, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(1, o.getCustomer_id());
                }

                
                String emp = o.getEmployee_id();
                if (emp == null || emp.trim().isEmpty()) {
                    ps.setNull(2, java.sql.Types.VARCHAR);
                } else {
                    ps.setString(2, emp.trim());
                }

                ps.setTimestamp(3,
                        o.getOrder_date() != null
                        ? Timestamp.valueOf(o.getOrder_date())
                        : Timestamp.valueOf(LocalDateTime.now())
                );

                ps.setFloat(4, o.getTotal_amount());
                ps.setString(5, o.getPayment_method());

                
                String voucher = o.getVoucher_code();
                if (voucher == null || voucher.trim().isEmpty() || "NONE".equalsIgnoreCase(voucher.trim())) {
                    ps.setNull(6, java.sql.Types.VARCHAR);
                } else {
                    ps.setString(6, voucher.trim());
                }

                ps.setFloat(7, o.getDiscount_value());

                int affected = ps.executeUpdate();
                if (affected <= 0) {
                    con.rollback();
                    return false;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }
                    newOrderId = rs.getInt(1);
                }
            }

            // 2) Insert order_items (batch)
            try (PreparedStatement psIt = con.prepareStatement(sqlItem)) {

                for (Cart_detailController.CartItemRow r : items) {
                    if (r == null) {
                        continue;
                    }

                    int qty = r.getQuantity();
                    if (qty <= 0) {
                        continue;
                    }

                    BigDecimal unit = r.getUnitPrice();
                    if (unit == null) {
                        unit = BigDecimal.ZERO;
                    }

                    psIt.setInt(1, newOrderId);
                    psIt.setString(2, r.productIdProperty().get());
                    psIt.setString(3, r.nameProperty().get());
                    psIt.setString(4, r.sizeProperty().get());
                    psIt.setInt(5, qty);
                    psIt.setBigDecimal(6, unit);

                    psIt.addBatch();
                }

                int[] batch = psIt.executeBatch();
                if (batch.length == 0) {
                    con.rollback();
                    return false;
                }
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
