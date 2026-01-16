package dao;

import com.ckid.ConnectDB;
import model.IngredientHistory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class IngredientsHistoryDAO {
    private Connection getConnection() {
        return new ConnectDB().getConnect();
    }

    /**
     * @param from LocalDateTime (nullable)
     * @param to LocalDateTime (nullable)
     * @param typeFilter "All" / "Import" / "Export" (nullable)
     */
    public List<IngredientHistory> getHistory(LocalDateTime from, LocalDateTime to, String typeFilter) {
        List<IngredientHistory> list = new ArrayList<>();

        // base union
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT * FROM (")
           .append("   SELECT 'IMPORT' AS type, import_date AS action_date, ingredient_id, ingredient_name, unit, ")
           .append("          quantity_import AS quantity, employee_id ")
           .append("   FROM import_ingredients ")
           .append("   UNION ALL ")
           .append("   SELECT 'EXPORT' AS type, taken_date AS action_date, ingredient_id, ingredient_name, unit, ")
           .append("          quantity_taken AS quantity, employee_id ")
           .append("   FROM employees_ingredients ")
           .append(") t WHERE 1=1 ");

        // filter by time
        if (from != null) sql.append(" AND t.action_date >= ? ");
        if (to != null)   sql.append(" AND t.action_date <= ? ");

        // filter by type
        boolean filterType = typeFilter != null && !typeFilter.equalsIgnoreCase("All");
        if (filterType) sql.append(" AND t.type = ? ");

        sql.append(" ORDER BY t.action_date DESC");

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int idx = 1;

            if (from != null) ps.setTimestamp(idx++, Timestamp.valueOf(from));
            if (to != null)   ps.setTimestamp(idx++, Timestamp.valueOf(to));

            if (filterType) {
                // UI: Import/Export -> DB type: IMPORT/EXPORT
                String dbType = typeFilter.equalsIgnoreCase("Import") ? "IMPORT" : "EXPORT";
                ps.setString(idx++, dbType);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    IngredientHistory h = new IngredientHistory(
                            rs.getString("type"),
                            rs.getTimestamp("action_date").toLocalDateTime(),
                            rs.getString("ingredient_id"),
                            rs.getString("ingredient_name"),
                            rs.getString("unit"),
                            rs.getDouble("quantity"),
                            rs.getString("employee_id")
                    );
                    list.add(h);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception ex) {
            System.getLogger(IngredientsHistoryDAO.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }

        return list;
    }
}
