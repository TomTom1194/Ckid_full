package dao;

import com.ckid.ConnectDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Product;

public class ProductDAO {

    private Connection getConnection() {
        return new ConnectDB().getConnect();
    }

    public ObservableList<Product> findAllWithSizes() {
        ObservableList<Product> result = FXCollections.observableArrayList();

        String sql
                = "SELECT p.product_id, p.name, p.image, p.category, p.description, "
                + "       ps.size, ps.price "
                + "FROM product p "
                + "LEFT JOIN product_size ps ON ps.product_id = p.product_id "
                + "WHERE p.is_active = 1 "
                + "ORDER BY p.product_id";

        Map<String, Product> map = new LinkedHashMap<>();

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String productId = rs.getString("product_id");

                Product p = map.get(productId);
                if (p == null) {
                    p = new Product(
                            productId,
                            rs.getString("name"),
                            rs.getString("image"),
                            rs.getString("category"),
                            rs.getString("description")
                    );
                    map.put(productId, p);
                }

                String sizeStr = rs.getString("size");
                BigDecimal price = rs.getBigDecimal("price");

                if (sizeStr != null && price != null) {
                    Product.Size size = Product.Size.valueOf(sizeStr);
                    p.putPrice(size, price);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        result.addAll(map.values());
        return result;
    }

    public ObservableList<Product> findByCategoryWithSizes(String category) {
        ObservableList<Product> result = FXCollections.observableArrayList();

        String sql
                = "SELECT p.product_id, p.name, p.image, p.category, p.description, "
                + "       ps.size, ps.price "
                + "FROM product p "
                + "LEFT JOIN product_size ps ON ps.product_id = p.product_id "
                + "WHERE p.is_active = 1 AND p.category = ? "
                + "ORDER BY p.product_id";

        Map<String, Product> map = new LinkedHashMap<>();

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, category);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String productId = rs.getString("product_id");

                    Product p = map.get(productId);
                    if (p == null) {
                        p = new Product(
                                productId,
                                rs.getString("name"),
                                rs.getString("image"),
                                rs.getString("category"),
                                rs.getString("description")
                        );
                        map.put(productId, p);
                    }

                    String sizeStr = rs.getString("size");
                    BigDecimal price = rs.getBigDecimal("price");
                    if (sizeStr != null && price != null) {
                        p.putPrice(Product.Size.valueOf(sizeStr), price);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        result.addAll(map.values());
        return result;
    }

    public boolean deleteProduct(String productId) {
        if (productId == null || productId.isBlank()) {
            return false;
        }

        String sqlSize = "DELETE FROM product_size WHERE product_id = ?";
        String sqlProd = "DELETE FROM product WHERE product_id = ?";

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement ps1 = con.prepareStatement(sqlSize); PreparedStatement ps2 = con.prepareStatement(sqlProd)) {

                ps1.setString(1, productId);
                ps1.executeUpdate();

                ps2.setString(1, productId);
                int affected = ps2.executeUpdate();

                con.commit();
                return affected > 0;
            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProduct(Product p) {
        String sql
                = "UPDATE product SET name=?, image=?, category=?, description=? "
                + "WHERE product_id=?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setString(2, p.getImage());

            ps.setString(3, p.getCategory());
            ps.setString(4, p.getDescription());
            ps.setString(5, p.getProduct_id());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean upsertProductSize(String productId, Product.Size size, BigDecimal price) {
        String sql
                = "INSERT INTO product_size(product_id, size, price) "
                + "VALUES(?,?,?) "
                + "ON DUPLICATE KEY UPDATE price = VALUES(price)";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, productId);
            ps.setString(2, size.name());
            ps.setBigDecimal(3, price);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProductImage(String productId, String imageName) {
        String sql = "UPDATE product SET image=? WHERE product_id=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, imageName);
            ps.setString(2, productId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addProduct(Product p) {
        if (p == null) {
            return false;
        }
        if (p.getProduct_id() == null || p.getProduct_id().isBlank()) {
            return false;
        }
        if (p.getName() == null || p.getName().isBlank()) {
            return false;
        }

        String sqlProd
                = "INSERT INTO product(product_id, name, image, category, description) "
                + "VALUES(?,?,?,?,?)";

        String sqlSize
                = "INSERT INTO product_size(product_id, size, price) VALUES(?,?,?)";

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psProd = con.prepareStatement(sqlProd); PreparedStatement psSize = con.prepareStatement(sqlSize)) {

                psProd.setString(1, p.getProduct_id());
                psProd.setString(2, p.getName());
                psProd.setString(3, p.getImage());
                psProd.setString(4, p.getCategory());
                psProd.setString(5, p.getDescription());

                int affectedProd = psProd.executeUpdate();
                if (affectedProd <= 0) {
                    con.rollback();
                    return false;
                }

                Map<Product.Size, BigDecimal> prices = null;
                try {

                    prices = (Map<Product.Size, BigDecimal>) p.getPrice(Product.Size.M);
                } catch (Exception ignored) {

                }

                if (prices != null) {
                    for (Map.Entry<Product.Size, BigDecimal> e : prices.entrySet()) {
                        if (e.getKey() == null || e.getValue() == null) {
                            continue;
                        }

                        psSize.setString(1, p.getProduct_id());
                        psSize.setString(2, e.getKey().name());
                        psSize.setBigDecimal(3, e.getValue());
                        psSize.addBatch();
                    }
                    psSize.executeBatch();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hideProduct(String productId) {
        String sql = "UPDATE product SET is_active = 0 WHERE product_id = ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, productId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getNextProductNumber(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            return 1;
        }

        String sql
                = "SELECT MAX(CAST(SUBSTRING(product_id, 3) AS UNSIGNED)) AS max_num "
                + "FROM product "
                + "WHERE product_id LIKE ?";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, prefix.trim().toUpperCase() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int max = rs.getInt("max_num"); // null => 0
                    return max + 1;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1;
    }

    public boolean existsByName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }

        String sql = "SELECT 1 FROM product WHERE LOWER(name) = LOWER(?) LIMIT 1";

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ObservableList<Product> searchByNameWithSizes(String keyword) {
        ObservableList<Product> result = FXCollections.observableArrayList();

        String sql
                = "SELECT p.product_id, p.name, p.image, p.category, p.description, "
                + "       ps.size, ps.price "
                + "FROM product p "
                + "LEFT JOIN product_size ps ON ps.product_id = p.product_id "
                + "WHERE p.is_active = 1 AND LOWER(p.name) LIKE LOWER(?) "
                + "ORDER BY p.product_id";

        Map<String, Product> map = new LinkedHashMap<>();

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String productId = rs.getString("product_id");

                    Product p = map.get(productId);
                    if (p == null) {
                        p = new Product(
                                productId,
                                rs.getString("name"),
                                rs.getString("image"),
                                rs.getString("category"),
                                rs.getString("description")
                        );
                        map.put(productId, p);
                    }

                    String sizeStr = rs.getString("size");
                    BigDecimal price = rs.getBigDecimal("price");
                    if (sizeStr != null && price != null) {
                        p.putPrice(Product.Size.valueOf(sizeStr), price);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        result.addAll(map.values());
        return result;
    }

    public ObservableList<Product> searchByCategoryAndNameWithSizes(String category, String keyword) {
        ObservableList<Product> result = FXCollections.observableArrayList();

        String sql
                = "SELECT p.product_id, p.name, p.image, p.category, p.description, "
                + "       ps.size, ps.price "
                + "FROM product p "
                + "LEFT JOIN product_size ps ON ps.product_id = p.product_id "
                + "WHERE p.is_active = 1 AND p.category = ? AND LOWER(p.name) LIKE LOWER(?) "
                + "ORDER BY p.product_id";

        Map<String, Product> map = new LinkedHashMap<>();

        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, category);
            ps.setString(2, "%" + keyword.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String productId = rs.getString("product_id");

                    Product p = map.get(productId);
                    if (p == null) {
                        p = new Product(
                                productId,
                                rs.getString("name"),
                                rs.getString("image"),
                                rs.getString("category"),
                                rs.getString("description")
                        );
                        map.put(productId, p);
                    }

                    String sizeStr = rs.getString("size");
                    BigDecimal price = rs.getBigDecimal("price");
                    if (sizeStr != null && price != null) {
                        p.putPrice(Product.Size.valueOf(sizeStr), price);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        result.addAll(map.values());
        return result;
    }

    public boolean existsByNameExceptId(String name, String excludeId) {
        String sql = "SELECT 1 FROM product WHERE LOWER(name)=LOWER(?) AND product_id <> ? LIMIT 1";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
