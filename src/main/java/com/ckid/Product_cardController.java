package com.ckid;

import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import model.Product;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.geometry.Side;
import java.util.function.Consumer;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import model.Employees;

public class Product_cardController implements Initializable {

    @FXML
    private Label lblName;
    @FXML
    private Label lblPrice;
    @FXML
    private ImageView imgProduct;
    @FXML
    private ComboBox<Product.Size> cbSize;
    @FXML
    private Label lblQty;
    @FXML
    private Button btnAdd;

    private Product product;
    private int qty = 0;

    private Consumer<Product> onEdit;
    private Consumer<Product> onDelete;

    private TriConsumer<Product, Product.Size, Integer> onAddToCart;

    private final NumberFormat nf
            = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
    @FXML
    private Button btnOption;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbSize.getItems().setAll(Product.Size.M, Product.Size.L);
        cbSize.getSelectionModel().select(Product.Size.M);
        lblQty.setText("0");

        cbSize.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (product != null && newVal != null) {
                updatePrice(newVal);
            }
        });
        applyRolePermission();
    }

    public void setData(Product p) {
        this.product = p;
        lblName.setText(p.getName());

        updatePrice(cbSize.getValue());

        try {
            String img = p.getImage();

            if (img == null || img.isBlank()) {
                imgProduct.setImage(null);
                return;
            }

            Path imgPath = Path.of(img);

            
//            if (!imgPath.isAbsolute()) {
//                imgPath = Path.of(System.getProperty("user.dir"), "uploads", img);
//            }

            if (Files.exists(imgPath)) {
                imgProduct.setImage(new Image(
                        imgPath.toUri().toString() + "?t=" + System.currentTimeMillis(),
                        true
                ));
            } else {
                imgProduct.setImage(null);
            }

        } catch (Exception ex) {
            imgProduct.setImage(null);
            ex.printStackTrace();
        }
    }

    private void updatePrice(Product.Size size) {
        if (product == null || size == null) {
            return;
        }
        lblPrice.setText(nf.format(product.getPrice(size)) + " đ");
    }

    public void setOnAddToCart(TriConsumer<Product, Product.Size, Integer> cb) {
        this.onAddToCart = cb;
    }

    @FXML
    private void decreaseQty(ActionEvent event) {
        if (qty > 0) {
            qty--;
        }
        lblQty.setText(String.valueOf(qty));
    }

    @FXML
    private void increaseQty(ActionEvent event) {
        qty++;
        lblQty.setText(String.valueOf(qty));
    }

    @FXML
    private void addToCart(ActionEvent event) {
        if (product == null) {
            return;
        }

        Product.Size size = cbSize.getValue();
        if (size == null) {
            size = Product.Size.M;
        }

        BigDecimal price = product.getPrice(size);
        if (price == null || price.signum() <= 0) {
            new Alert(Alert.AlertType.WARNING,
                    "This size has no price. Please choose another size.")
                    .show();
            return;
        }

        if (qty <= 0) {
            new Alert(Alert.AlertType.WARNING,
                    "Quantity must be at least 1.")
                    .show();

            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm");
        confirm.setHeaderText("Add to cart?");
        confirm.setContentText(
                product.getName()
                + "\nSize: " + size
                + "\nPrice: " + price.toPlainString()
                + "\nQuantity: " + qty
        );

        Optional<ButtonType> rs = confirm.showAndWait();
        if (rs.isEmpty() || rs.get() != ButtonType.OK) {
            return;
        }

        if (onAddToCart != null) {
            onAddToCart.accept(product, size, qty);
        }

        qty = 1;
        lblQty.setText("1");
    }

    public void setOnEdit(Consumer<Product> cb) {
        this.onEdit = cb;
    }

    public void setOnDelete(Consumer<Product> cb) {
        this.onDelete = cb;
    }

    @FXML
    private void onOption(ActionEvent event) {
        if (product == null) {
            return;
        }

        MenuItem miEdit = new MenuItem("Edit");
        MenuItem miDelete = new MenuItem("Delete");

        miEdit.setOnAction(e -> {
            if (onEdit != null) {
                onEdit.accept(product);
            }
        });

        miDelete.setOnAction(e -> {
            if (onDelete != null) {
                onDelete.accept(product);
            }
        });

        ContextMenu menu = new ContextMenu(miEdit, miDelete);
        menu.show(btnOption, Side.BOTTOM, 0, 0);
    }

    @FunctionalInterface
    public interface TriConsumer<A, B, C> {

        void accept(A a, B b, C c);
    }
    
    private void applyRolePermission() {
    Employees emp = SessionController.get();
    if (emp == null) return;

    String role = emp.getRole();
    role = role == null ? "" : role.trim().toUpperCase();

    if ("LEADER".equals(role) || "STAFF".equals(role)) {
        btnOption.setVisible(false);
        btnOption.setManaged(false);
    }
}

}
