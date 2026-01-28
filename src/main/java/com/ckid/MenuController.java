package com.ckid;

import com.ckid.Cart_detailController.CartItemRow;
import dao.ProductDAO;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Employees;
import model.Product;

public class MenuController implements Initializable {

    @FXML
    private FlowPane fpProducts;

    private ProductDAO productDAO = new ProductDAO();
    @FXML
    private Button btnAdd;
    @FXML
    private Label lblquantity;
    @FXML
    private Label lbltotal;
    @FXML
    private Button btnDetail;
    @FXML
    private Button btnCancel;

    private final NumberFormat nf
            = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private final ObservableList<Cart_detailController.CartItemRow> cartRows
            = javafx.collections.FXCollections.observableArrayList();

    @FXML
    private HBox menuCart;
    @FXML
    private Button btnAll;
    @FXML
    private Button btnMilktea;
    @FXML
    private Button btnCoffee;
    @FXML
    private Button btnJuice;
    @FXML
    private Button btnSmoothie;
    @FXML
    private Button btnCake;
    @FXML
    private Button btnSnack;
    @FXML
    private TextField tfSearchProduct;

    private String currentCategory = "ALL";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadProducts();
        cartRows.addListener((javafx.collections.ListChangeListener<Cart_detailController.CartItemRow>) c -> {
            while (c.next()) {
                if (c.wasAdded()) {
                    for (Cart_detailController.CartItemRow r : c.getAddedSubList()) {

                        r.quantityProperty().addListener((obs, oldV, newV) -> recalcMenuCart());
                    }
                }
            }
            recalcMenuCart();
        });
        setActive(btnAll);

        applyRolePermission();

        tfSearchProduct.textProperty().addListener((obs, o, n) -> loadProductsByFilter());

    }

    private void loadProducts() {
        
        loadProductsByFilter();
    }

    private void loadProductsByFilter() {
        String kw = tfSearchProduct.getText() == null ? "" : tfSearchProduct.getText().trim();

        ObservableList<Product> list;

        boolean hasKeyword = !kw.isBlank();
        boolean isAll = currentCategory.equalsIgnoreCase("ALL");

        if (hasKeyword && isAll) {
            list = productDAO.searchByNameWithSizes(kw);
        } else if (hasKeyword) {
            list = productDAO.searchByCategoryAndNameWithSizes(currentCategory, kw);
        } else if (isAll) {
            list = productDAO.findAllWithSizes();
        } else {
            list = productDAO.findByCategoryWithSizes(currentCategory);
        }

        renderProducts(list);
    }

    private void renderProducts(ObservableList<Product> products) {
        fpProducts.getChildren().clear();

        for (Product p : products) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/product_card.fxml"));
                Parent card = loader.load();

                Product_cardController cardController = loader.getController();
                cardController.setData(p);

                cardController.setOnDelete(product -> {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Confirm");
                    alert.setHeaderText("Delete product?");
                    alert.setContentText(product.getProduct_id() + " - " + product.getName());

                    Optional<ButtonType> rs = alert.showAndWait();
                    if (rs.isPresent() && rs.get() == ButtonType.OK) {
                        boolean ok = productDAO.hideProduct(product.getProduct_id());
                        if (ok) {
                            new Alert(Alert.AlertType.INFORMATION,
                                    "Delete successful!\n" + product.getProduct_id() + " - " + product.getName())
                                    .showAndWait();
                            loadProductsByFilter();
                        } else {
                            new Alert(Alert.AlertType.ERROR, "Delete failed!").show();
                        }
                    }
                });

                cardController.setOnEdit(product -> {
                    try {
                        FXMLLoader editLoader = new FXMLLoader(getClass().getResource("/view/product_edit.fxml"));
                        Parent root = editLoader.load();

                        Product_editController editController = editLoader.getController();
                        editController.setProduct(product);

                        Stage stage = new Stage();
                        stage.setTitle("Edit Product");
                        stage.initModality(Modality.APPLICATION_MODAL);
                        stage.setScene(new Scene(root));
                        stage.showAndWait();

                        loadProductsByFilter();
                    } catch (IOException e) {
                        e.printStackTrace();
                        new Alert(Alert.AlertType.ERROR, "Cannot open edit form").show();
                    }
                });

                cardController.setOnAddToCart((product, size, qty) -> {
                    BigDecimal price = product.getPrice(size);
                    if (price == null || price.signum() <= 0) {
                        return;
                    }
                    addOrUpdateCart(product, size, price, qty);
                });

                fpProducts.getChildren().add(card);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onAdd(ActionEvent event
    ) {
        try {
            FXMLLoader addLoader = new FXMLLoader(getClass().getResource("/view/product_add.fxml"));
            Parent root = addLoader.load();

            Stage stage = new Stage();
            stage.setTitle("Add Product");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadProducts();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Cannot open add form").show();
        }
    }

    @FXML
    private void onViewDetail(ActionEvent event) {
        try {
            FXMLLoader loader
                    = new FXMLLoader(getClass().getResource("/view/cart_detail.fxml"));
            Parent root = loader.load();

            Cart_detailController controller = loader.getController();

            controller.setCartData(cartRows);

            Stage stage = new Stage();
            stage.setTitle("Cart Detail");
            stage.initModality(Modality.APPLICATION_MODAL);

            Stage owner = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.initOwner(owner);

            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Cannot open cart detail view").show();
        }
    }

    @FXML
    private void onCancel(ActionEvent event) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Clear cart?", ButtonType.OK, ButtonType.CANCEL);

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            cartRows.clear();
        }
    }

    private void recalcMenuCart() {
        int qty = 0;
        BigDecimal total = BigDecimal.ZERO;

        for (Cart_detailController.CartItemRow r : cartRows) {
            qty += r.getQuantity();
            total = total.add(
                    r.getUnitPrice().multiply(BigDecimal.valueOf(r.getQuantity()))
            );
        }

        lblquantity.setText(String.valueOf(qty));
        lbltotal.setText(nf.format(total) + " đ");

        boolean show = qty > 0;
        menuCart.setVisible(show);
        menuCart.setManaged(show);
    }

    private void addOrUpdateCart(Product product, Product.Size size, BigDecimal price, int qty) {
        for (CartItemRow r : cartRows) {
            if (r.productIdProperty().get().equals(product.getProduct_id())
                    && r.sizeProperty().get().equals(size.name())) {

                r.quantityProperty().set(r.getQuantity() + qty);
                return;
            }
        }

        cartRows.add(new CartItemRow(
                product.getProduct_id(),
                product.getName(),
                size.name(),
                price,
                qty
        ));
    }

    @FXML
    private void sortAll(ActionEvent event) {
        currentCategory = "ALL";
        setActive(btnAll);
        loadProductsByFilter();
    }

    @FXML
    private void sortMilktea(ActionEvent event) {
        currentCategory = "MILK TEA";
        setActive(btnMilktea);
        loadProductsByFilter();
    }

    @FXML
    private void sortCoffee(ActionEvent event) {
        currentCategory = "COFFEE";
        setActive(btnCoffee);
        loadProductsByFilter();
    }

    @FXML
    private void sortJuice(ActionEvent event) {
        currentCategory = "JUICE";
        setActive(btnJuice);
        loadProductsByFilter();
    }

    @FXML
    private void sortSmoothie(ActionEvent event) {
        currentCategory = "SMOOTHIE";
        setActive(btnSmoothie);
        loadProductsByFilter();
    }

    @FXML
    private void sortCake(ActionEvent event) {
        currentCategory = "CAKE";
        setActive(btnCake);
        loadProductsByFilter();
    }

    @FXML
    private void sortSnack(ActionEvent event) {
        currentCategory = "SNACK";
        setActive(btnSnack);
        loadProductsByFilter();
    }

    @FXML
    private void onSearchProduct(ActionEvent event) {
        loadProductsByFilter();
    }

    private void applyRolePermission() {
        Employees emp = SessionController.get();
        if (emp == null) {
            return;
        }

        String role = emp.getRole();
        role = role == null ? "" : role.trim().toUpperCase();

        if ("LEADER".equals(role) || "STAFF".equals(role)) {
            btnAdd.setVisible(false);
            btnAdd.setManaged(false);
        }
    }

    private void setActive(Button active) {
        List<Button> all = List.of(btnAll, btnMilktea, btnCoffee, btnJuice, btnSmoothie, btnCake, btnSnack);
        for (Button b : all) {
            b.getStyleClass().remove("active");
        }
        if (active != null) {
            active.getStyleClass().add("active");
        }
    }

}
