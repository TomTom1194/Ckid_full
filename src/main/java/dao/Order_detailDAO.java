package dao;

import com.ckid.ConnectDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.OrderItem;
import model.Voucher;

public class Order_detailDAO {

    private Connection getConnection() {
        return new ConnectDB().getConnect();
    }

    private OrderItem mapRow(ResultSet rs) throws SQLException {
        return new OrderItem(
                rs.getInt("order_id"),
                rs.getString("product_id"),
                rs.getString("name_product"),
                rs.getString("size"),
                rs.getInt("quantity"),
                rs.getBigDecimal("unit_price")
        );
    }

    /** Lấy danh sách item theo order_id */
    public ObservableList<OrderItem> findItemsByOrderId(int orderId) {
        ObservableList<OrderItem> list = FXCollections.observableArrayList();

        String sql =
        "SELECT order_id, product_id, name_product, size, quantity, unit_price " +
        "FROM order_items " +
        "WHERE order_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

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

    /** Tính tổng tiền = SUM(quantity * unit_price) */
    public BigDecimal calcItemsTotal(int orderId) {
        String sql =
        "SELECT COALESCE(SUM(COALESCE(quantity,0) * COALESCE(unit_price,0)), 0) AS total "
               + "FROM order_items WHERE order_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return BigDecimal.ZERO;
    }
    
    
    
    
}
