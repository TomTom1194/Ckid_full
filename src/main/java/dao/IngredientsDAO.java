package dao;

import com.ckid.ConnectDB;
import model.Ingredients;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class IngredientsDAO {

    private Connection getConnection() throws SQLException {
        return new ConnectDB().getConnect();
    }

    // =========================
    // 1) LOAD INGREDIENTS
    // =========================
    public List<Ingredients> getAllIngredients() {
        List<Ingredients> list = new ArrayList<>();

        String sql
                = "SELECT ingredient_id, name, unit, unit_price, "
                + "supplier, expiry_date, stock, safety_stock "
                + "FROM ingredient";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ingredients ing = new Ingredients();
                ing.setIngredient_id(rs.getString("ingredient_id"));
                ing.setName(rs.getString("name"));
                ing.setUnit(rs.getString("unit"));
                ing.setUnit_price(rs.getDouble("unit_price"));
                ing.setSupplier(rs.getString("supplier"));

                Date d = rs.getDate("expiry_date");
                if (d != null) {
                    ing.setExpiry_date(d.toLocalDate());
                }

                ing.setStock(rs.getInt("stock"));          // ✅ ĐÚNG
                ing.setSafety_stock(rs.getInt("safety_stock"));

                list.add(ing);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // =========================
    // 2) GET INGREDIENT BY ID (TX)
    // =========================
    private Ingredients getByIdTx(Connection con, String ingredientId) throws SQLException {

        String sql
                = "SELECT ingredient_id, name, unit, unit_price, "
                + "supplier, expiry_date, stock, safety_stock "
                + "FROM ingredient "
                + "WHERE ingredient_id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ingredientId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ingredients ing = new Ingredients();
                    ing.setIngredient_id(rs.getString("ingredient_id"));
                    ing.setName(rs.getString("name"));
                    ing.setUnit(rs.getString("unit"));
                    ing.setUnit_price(rs.getDouble("unit_price"));
                    ing.setSupplier(rs.getString("supplier"));

                    Date d = rs.getDate("expiry_date");
                    if (d != null) {
                        ing.setExpiry_date(d.toLocalDate());
                    }

                    ing.setStock(rs.getInt("stock"));        // ✅
                    ing.setSafety_stock(rs.getInt("safety_stock"));

                    return ing;
                }
            }
        }
        return null;
    }

    // =========================
    // 3) IMPORT STOCK (int)
    // =========================
    public boolean importStock(String ingredientId, int quantityImport, String employeeId) {
        Connection con = null;
        try {
            con = getConnection();
            con.setAutoCommit(false);

            Ingredients ing = getByIdTx(con, ingredientId);
            if (ing == null) {
                con.rollback();
                return false;
            }

            // tăng tồn kho thực tế
            String up = "UPDATE ingredient SET stock = stock + ? WHERE ingredient_id = ?";
            try (PreparedStatement ps = con.prepareStatement(up)) {
                ps.setInt(1, quantityImport);
                ps.setString(2, ingredientId);
                ps.executeUpdate();
            }

            // ghi log import
            String ins = "INSERT INTO import_ingredients "
                    + "(ingredient_id, import_date, ingredient_name, unit, quantity_import, employee_id) "
                    + "VALUES (?,?,?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(ins)) {
                ps.setString(1, ingredientId);
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(3, ing.getName());
                ps.setString(4, ing.getUnit());
                ps.setInt(5, quantityImport);
                ps.setString(6, employeeId);
                ps.executeUpdate();
            }

            con.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ignored) {
            }
            return false;
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                }
            } catch (Exception ignored) {
            }
            try {
                if (con != null) {
                    con.close();
                }
            } catch (Exception ignored) {
            }
        }
    }

    // =========================
    // 4) EXPORT RESULT (FLOAT)
    // =========================
    public static class ExportResult {

        public boolean success;
        public String message;
        public float remaining;

        public static ExportResult ok(float remaining) {
            ExportResult r = new ExportResult();
            r.success = true;
            r.remaining = remaining;
            return r;
        }

        public static ExportResult fail(String msg) {
            ExportResult r = new ExportResult();
            r.success = false;
            r.message = msg;
            return r;
        }
    }

    // =========================
    // 5) EXPORT STOCK (int)
    // =========================
    public ExportResult exportStock(String ingredientId, int quantityExport, String employeeId) {
        Connection con = null;
        try {
            con = getConnection();
            con.setAutoCommit(false);

            Ingredients ing = getByIdTx(con, ingredientId);
            if (ing == null) {
                con.rollback();
                return ExportResult.fail("Không tìm thấy nguyên liệu.");
            }

            float stockNow = ing.getStock();
            if (quantityExport > stockNow) {
                con.rollback();
                return ExportResult.fail("Xuất vượt tồn kho. Tồn hiện tại: " + stockNow);
            }

            // trừ tồn kho thực tế
            String up = "UPDATE ingredient SET stock = stock - ? WHERE ingredient_id = ?";

            try (PreparedStatement ps = con.prepareStatement(up)) {
                ps.setInt(1, quantityExport);
                ps.setString(2, ingredientId);
                ps.executeUpdate();
            }

            float remaining = stockNow - quantityExport;

            // ghi log export
            String ins = "INSERT INTO employees_ingredients "
                    + "(taken_date, ingredient_id, quantity_taken, employee_id, ingredient_name, unit) "
                    + "VALUES (?,?,?,?,?,?)";
            try (PreparedStatement ps = con.prepareStatement(ins)) {
                ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                ps.setString(2, ingredientId);
                ps.setFloat(3, quantityExport);
                ps.setString(4, employeeId);
                ps.setString(5, ing.getName());
                ps.setString(6, ing.getUnit());
                ps.executeUpdate();
            }

            con.commit();
            return ExportResult.ok(remaining);

        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ignored) {
            }
            return ExportResult.fail("Lỗi DB.");
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                }
            } catch (Exception ignored) {
            }
            try {
                if (con != null) {
                    con.close();
                }
            } catch (Exception ignored) {
            }
        }
    }

    // =========================
    // 6) DELETE INGREDIENT
    // =========================
    public void deleteIngredient(String ingredientId) {
        String sql = "DELETE FROM ingredient WHERE ingredient_id = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ingredientId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // 7) INSERT INGREDIENT (ADD)
    // =========================
    public boolean insertIngredient(Ingredients i) {
        String sql = "INSERT INTO ingredient (ingredient_id, name, unit, unit_price, supplier, expiry_date, safety_stock,stock) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?,?)";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, i.getIngredient_id());
            ps.setString(2, i.getName());
            ps.setString(3, i.getUnit());
            ps.setDouble(4, i.getUnit_price());
            ps.setString(5, i.getSupplier());

            if (i.getExpiry_date() == null) {
                ps.setNull(6, java.sql.Types.DATE);
            } else {
                ps.setDate(6, java.sql.Date.valueOf(i.getExpiry_date()));
            }

            ps.setInt(7, i.getSafety_stock());
            ps.setInt(8, 0);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================
    // 8) UPDATE INGREDIENT (EDIT)
    // =========================
    public void updateIngredient(Ingredients i) {
        String sql = "UPDATE ingredient SET name=?, unit=?, unit_price=?, supplier=?, expiry_date=?, safety_stock=? "
                + "WHERE ingredient_id=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, i.getName());
            ps.setString(2, i.getUnit());
            ps.setDouble(3, i.getUnit_price());
            ps.setString(4, i.getSupplier());
            

            if (i.getExpiry_date() != null) {
                ps.setDate(5, Date.valueOf(i.getExpiry_date()));
            } else {
                ps.setNull(5, Types.DATE);
            }

            ps.setInt(6, i.getSafety_stock());
            ps.setString(7, i.getIngredient_id());
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Ingredients> searchbyname(String name) {
        List<Ingredients> list = new ArrayList<>();

        String sql
                = "SELECT * "
                + "FROM ingredient "
                + "WHERE name LIKE ?";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {

                LocalDate expiryDate = rs.getDate("expiry_date") != null
                        ? rs.getDate("expiry_date").toLocalDate()
                        : null;

                Ingredients ing = new Ingredients(
                        rs.getString("ingredient_id"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getDouble("unit_price"),
                        rs.getString("supplier"),
                        expiryDate,
                        rs.getInt("safety_stock"),
                        rs.getInt("stock")
                );

                list.add(ing);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public String generateNextIngredientId() {
        String sql = "SELECT MAX(ingredient_id) AS max_id FROM ingredient WHERE ingredient_id LIKE 'ING%'";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            int next = 1; // default ING001

            if (rs.next()) {
                String maxId = rs.getString("max_id"); // ví dụ ING057
                if (maxId != null && maxId.startsWith("ING")) {
                    String numberPart = maxId.substring(3); // "057"
                    next = Integer.parseInt(numberPart) + 1;
                }
            }

            return "ING" + String.format("%03d", next);

        } catch (Exception e) {
            e.printStackTrace();
            return "ING001";
        }
    }

    public boolean existsByNameAndSupplier(String name, String supplier) {
        String sql = "SELECT 1 FROM ingredient "
                + "WHERE LOWER(TRIM(name)) = LOWER(TRIM(?)) "
                + "  AND LOWER(TRIM(supplier)) = LOWER(TRIM(?)) "
                + "LIMIT 1";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name == null ? "" : name.trim());
            ps.setString(2, supplier == null ? "" : supplier.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
