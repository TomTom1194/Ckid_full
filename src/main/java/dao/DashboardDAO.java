package dao;

import com.ckid.ConnectDB;
import com.ckid.DashboardController.ProductRankRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardDAO {

    private Connection getConnection() {
        return new ConnectDB().getConnect();
    }

    // ====== SECTION 1 ======
    /**
     * Revenue today (sum total_amount in orders for today)
     */
    public BigDecimal getRevenueToday() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) AS rev "
                + "FROM orders "
                + "WHERE DATE(order_date) = CURDATE()";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal v = rs.getBigDecimal("rev");
                return v != null ? v : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Orders today (count orders for today)
     */
    public int getOrdersToday() {
        String sql = "SELECT COUNT(*) AS c "
                + "FROM orders "
                + "WHERE DATE(order_date) = CURDATE()";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("c");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * New customers last N days (requires customers.register_date)
     */
    public int getNewCustomersLastNDays(int days) {
        String sql = "SELECT COUNT(*) AS c "
                + "FROM customers "
                + "WHERE register_date >= DATE_SUB(CURDATE(), INTERVAL ? DAY)";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Math.max(0, days - 1));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("c");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // ====== SECTION 2 ======
    /**
     * Revenue last N days: key MM-dd -> sum(total_amount)
     */
    public Map<LocalDate, Long> getRevenueByDay(LocalDate fromDate, LocalDate toDate) {

        String base
                = "SELECT DATE(o.order_date) AS d, SUM(o.total_amount) AS revenue "
                + "FROM orders o WHERE 1=1 ";

        Map<LocalDate, Long> out = new LinkedHashMap<>();

        try (Connection con = getConnection()) {
            StringBuilder sb = new StringBuilder(base);
            int idx = 1;

            if (fromDate != null) {
                sb.append(" AND o.order_date >= ? ");
            }
            if (toDate != null) {
                sb.append(" AND o.order_date < ? ");
            }

            sb.append(" GROUP BY DATE(o.order_date) ");
            sb.append(" ORDER BY d ASC ");

            try (PreparedStatement ps = con.prepareStatement(sb.toString())) {

                if (fromDate != null) {
                    ps.setTimestamp(idx++, Timestamp.valueOf(fromDate.atStartOfDay()));
                }
                if (toDate != null) {
                    ps.setTimestamp(idx++, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Date date = rs.getDate("d");
                        long revenue = rs.getLong("revenue");
                        if (date != null) {
                            out.put(date.toLocalDate(), revenue);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return out;
    }

    // ===================== 3) Revenue by Month (for 3/6/9/12 months) =====================
    public Map<YearMonth, Long> getRevenueByMonth(LocalDate fromDate, LocalDate toDate) {

        // MySQL: DATE_FORMAT(order_date, '%Y-%m') to group
        String base
                = "SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS ym, SUM(o.total_amount) AS revenue "
                + "FROM orders o WHERE 1=1 ";

        Map<YearMonth, Long> out = new LinkedHashMap<>();

        try (Connection con = getConnection()) {
            StringBuilder sb = new StringBuilder(base);
            int idx = 1;

            if (fromDate != null) {
                sb.append(" AND o.order_date >= ? ");
            }
            if (toDate != null) {
                sb.append(" AND o.order_date < ? ");
            }

            sb.append(" GROUP BY ym ");
            sb.append(" ORDER BY ym ASC ");

            try (PreparedStatement ps = con.prepareStatement(sb.toString())) {

                if (fromDate != null) {
                    ps.setTimestamp(idx++, Timestamp.valueOf(fromDate.atStartOfDay()));
                }
                if (toDate != null) {
                    ps.setTimestamp(idx++, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String ym = rs.getString("ym"); // "2026-01"
                        long revenue = rs.getLong("revenue");
                        if (ym != null && ym.length() == 7) {
                            int y = Integer.parseInt(ym.substring(0, 4));
                            int m = Integer.parseInt(ym.substring(5, 7));
                            out.put(YearMonth.of(y, m), revenue);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return out;
    }
    // ====== SECTION 3 ======

    public Map<String, Integer> getOrderQtyByCategory(LocalDate fromDate, LocalDate toDate) {

        String base =
            "SELECT p.category AS cate, SUM(oi.quantity) AS qty " +
            "FROM order_items oi " +
            "JOIN orders o ON o.order_id = oi.order_id " +
            "JOIN product p ON p.product_id = oi.product_id " +
            "WHERE 1=1 ";

        Map<String, Integer> out = new LinkedHashMap<>();

        try (Connection con = getConnection()) {
            StringBuilder sb = new StringBuilder(base);
            int idx = 1;

            if (fromDate != null) sb.append(" AND o.order_date >= ? ");
            if (toDate != null)   sb.append(" AND o.order_date < ? ");

            sb.append(" GROUP BY p.category ");
            sb.append(" ORDER BY p.category ASC ");

            try (PreparedStatement ps = con.prepareStatement(sb.toString())) {

                if (fromDate != null) ps.setTimestamp(idx++, Timestamp.valueOf(fromDate.atStartOfDay()));
                if (toDate != null)   ps.setTimestamp(idx++, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String cate = rs.getString("cate");
                        int qty = rs.getInt("qty");
                        if (cate != null) out.put(cate.trim().toUpperCase(), qty);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return out;
    }

    /**
     * Table ranking: group by name_product, sum quantity
     */
    public ObservableList<ProductRank> getTopProductsByOrderQtyLastNDays(int days, int limit) {
        String sql
                = "SELECT oi.name_product AS product_name, COALESCE(SUM(oi.quantity),0) qty "
                + "FROM orders o "
                + "JOIN order_items oi ON oi.order_id = o.order_id "
                + "WHERE o.order_date >= DATE_SUB(CURDATE(), INTERVAL ? DAY) "
                + "GROUP BY oi.name_product "
                + "ORDER BY qty DESC "
                + "LIMIT ?";

        ObservableList<ProductRank> list = FXCollections.observableArrayList();

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Math.max(0, days - 1));
            ps.setInt(2, Math.max(1, limit));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ProductRank(
                            rs.getString("product_name"),
                            rs.getInt("qty")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ===== DTO for ranking =====
    public static class ProductRank {

        private final String name;
        private final int qty;

        public ProductRank(String name, int qty) {
            this.name = name;
            this.qty = qty;
        }

        public String getName() {
            return name;
        }

        public int getQty() {
            return qty;
        }
    }

    public ObservableList<ProductRankRow> getProductRanking(LocalDate fromDate, LocalDate toDate) {

        String base
                = "SELECT oi.name_product AS product_name, SUM(oi.quantity) AS total_qty "
                + "FROM order_items oi "
                + "JOIN orders o ON o.order_id = oi.order_id "
                + "WHERE 1=1 ";

        ObservableList<ProductRankRow> result = FXCollections.observableArrayList();

        try (Connection con = getConnection()) {
            StringBuilder sb = new StringBuilder(base);
            int idx = 1;

            if (fromDate != null) {
                sb.append(" AND o.order_date >= ? ");
            }
            if (toDate != null) {
                sb.append(" AND o.order_date < ? "); // exclusive
            }
            sb.append(" GROUP BY oi.name_product ");
            sb.append(" ORDER BY total_qty DESC, product_name ASC ");

            try (PreparedStatement ps = con.prepareStatement(sb.toString())) {

                if (fromDate != null) {
                    ps.setTimestamp(idx++, Timestamp.valueOf(fromDate.atStartOfDay()));
                }
                if (toDate != null) {
                    ps.setTimestamp(idx++, Timestamp.valueOf(toDate.plusDays(1).atStartOfDay()));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    int rank = 1;
                    while (rs.next()) {
                        String name = rs.getString("product_name");
                        int qty = rs.getInt("total_qty");
                        result.add(new ProductRankRow(rank++, name, qty));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return result;
    }

    public ObservableList<ProductRankRow> getProductRankingLast30Days() {
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(29);
        return getProductRanking(from, today);
    }

    public ObservableList<ProductRankRow> getProductRankingLast12Months() {
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusMonths(12).plusDays(1);
        return getProductRanking(from, today);
    }
}
