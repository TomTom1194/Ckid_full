package com.ckid;

import dao.CustomersDAO;
import dao.OrderDAO;
import dao.VoucherDAO;
import java.math.BigDecimal;
import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.converter.IntegerStringConverter;
import model.Employees;
import model.Order;
import model.Product;
import model.Voucher;

public class Cart_detailController implements Initializable {

    @FXML
    private TextField tfCusPhone;
//    private ComboBox<String> cbVoucher;
    @FXML
    private ComboBox<String> cbPayment;

    @FXML
    private TableView<CartItemRow> tbItems;
    @FXML
    private TableColumn<CartItemRow, String> colProductId;
    @FXML
    private TableColumn<CartItemRow, String> colName;
    @FXML
    private TableColumn<CartItemRow, String> colSize;
    @FXML
    private TableColumn<CartItemRow, String> colUnitPrice;
    @FXML
    private TableColumn<CartItemRow, Integer> colQuantity;

    @FXML
    private Label lblDiscount;
    @FXML
    private Label lblTotal;
    @FXML
    private Label lblQty;

    @FXML
    private Button btnClose;
    @FXML
    private Button btnConfirm;

    private ObservableList<CartItemRow> items;

    private BigDecimal subTotal = BigDecimal.ZERO;
    private BigDecimal discountValue = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;
    private int totalQty = 0;
    private int currentCustomerId = 0;

    private final NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    @FXML
    private TableColumn<CartItemRow, Void> colAction;
    @FXML
    private TextField tfVoucher;
    @FXML
    private Button btnVoucher;

    private Voucher appliedVoucher = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        tbItems.setEditable(true);

        colProductId.setCellValueFactory(c -> c.getValue().productIdProperty());
        colName.setCellValueFactory(c -> c.getValue().nameProperty());
        colSize.setCellValueFactory(c -> c.getValue().sizeProperty());
        colUnitPrice.setCellValueFactory(c -> c.getValue().unitPriceTextProperty());
        colQuantity.setCellValueFactory(c -> c.getValue().quantityProperty().asObject());

        colQuantity.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colQuantity.setOnEditCommit(event -> {
            CartItemRow row = event.getRowValue();
            Integer newQty = event.getNewValue();
            tfVoucher.setOnAction(e -> onVoucherSearch(null));

            if (newQty == null || newQty <= 0) {
                new Alert(Alert.AlertType.WARNING, "Quantity must be >= 1").show();
                tbItems.refresh();
                return;
            }

            row.quantityProperty().set(newQty);
            recalcTotals();
        });

        colAction.setCellFactory(col -> new TableCell<CartItemRow, Void>() {
            private final Button btn = new Button("Clear");

            {
                btn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-text-fill: red;");
                btn.setOnAction(e -> {
                    CartItemRow item = getTableView().getItems().get(getIndex());

                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                            "Remove this item?", ButtonType.OK, ButtonType.CANCEL);

                    if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                        if (items != null) {
                            items.remove(item);
                        }
                        recalcTotals();
                    }
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });

//        cbVoucher.setItems(FXCollections.observableArrayList("NONE", "SALE10 (10%)", "SALE20 (20%)"));
//        cbVoucher.getSelectionModel().selectFirst();
        cbPayment.setItems(FXCollections.observableArrayList("CASH", "BANKING", "MOMO"));
        cbPayment.getSelectionModel().selectFirst();

//        cbVoucher.valueProperty().addListener((obs, o, n) -> recalcTotals());
        tfCusPhone.setOnAction(e -> onPhoneEnter());
    }

    public void setCartData(ObservableList<CartItemRow> cartRows) {
        this.items = cartRows;
        tbItems.setItems(this.items);
        recalcTotals();
    }

    public void setCartDataFromTuples(List<Product> products, List<Product.Size> sizes, List<Integer> qtys) {
        items.clear();
        if (products == null || sizes == null || qtys == null) {
            recalcTotals();
            return;
        }
        int n = Math.min(products.size(), Math.min(sizes.size(), qtys.size()));
        for (int i = 0; i < n; i++) {
            Product p = products.get(i);
            Product.Size s = sizes.get(i);
            int q = qtys.get(i) == null ? 0 : qtys.get(i);
            if (p == null || s == null || q <= 0) {
                continue;
            }

            BigDecimal unit = p.getPrice(s);
            if (unit == null) {
                unit = BigDecimal.ZERO;
            }

            items.add(new CartItemRow(
                    p.getProduct_id(),
                    p.getName(),
                    s.name(),
                    unit,
                    q
            ));
        }
        recalcTotals();
    }

    private void recalcTotals() {
        totalQty = 0;
        subTotal = BigDecimal.ZERO;

        for (CartItemRow r : items) {
            totalQty += r.getQuantity();
            subTotal = subTotal.add(r.getUnitPrice().multiply(BigDecimal.valueOf(r.getQuantity())));
        }

        // discount based on voucher
        discountValue = BigDecimal.ZERO;

        if (appliedVoucher != null) {
            // check min order
            BigDecimal min = appliedVoucher.getMinOrderValue();
            if (min != null && subTotal.compareTo(min) < 0) {
                // nếu không đủ min thì không áp dụng
                discountValue = BigDecimal.ZERO;
            } else {
                String type = appliedVoucher.getDiscountType() == null ? "" : appliedVoucher.getDiscountType().trim();
                BigDecimal value = appliedVoucher.getDiscountValue();

                if (value != null) {
                    if (type.equalsIgnoreCase("PERCENT")) {
                        // ví dụ: 10% => discount_value = 10
                        discountValue = subTotal.multiply(value).divide(new BigDecimal("100"));
                    } else if (type.equalsIgnoreCase("FIXED")) {
                        // giảm thẳng tiền
                        discountValue = value;
                    }
                }
            }
        }

// không cho discount > subtotal
        if (discountValue.compareTo(subTotal) > 0) {
            discountValue = subTotal;
        }

        total = subTotal.subtract(discountValue);

        lblQty.setText(String.valueOf(totalQty));
        lblDiscount.setText(nf.format(discountValue) + " đ");
        lblTotal.setText(nf.format(total) + " đ");
    }

    @FXML
    private void onConfirm(ActionEvent event) {
        String phone = tfCusPhone.getText() == null ? "" : tfCusPhone.getText().trim();

        if (items.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Cart is empty.").show();
            return;
        }

        if (!phone.isBlank() && !phone.matches("^\\d{9,10}$")) {
            new Alert(Alert.AlertType.WARNING, "Invalid phone number.").show();
            return;
        }

        String payment = cbPayment.getValue();
        if (payment == null || payment.isBlank()) {
            new Alert(Alert.AlertType.WARNING, "Please choose a payment method.").show();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm");
        confirm.setHeaderText("Confirm checkout?");
        confirm.setContentText(
                "Items: " + totalQty
                + "\nDiscount: " + nf.format(discountValue) + " đ"
                + "\nTotal: " + nf.format(total) + " đ"
                + "\nPayment: " + payment
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {

            int customerId = 0;
            if (!phone.isBlank()) {
                CustomersDAO customersDAO = new CustomersDAO();

                customerId = customersDAO.upsertAndAddPointsByPhone(phone, total);

                if (customerId <= 0) {
                    new Alert(Alert.AlertType.ERROR, "Upsert customer / update points failed!").show();
                    return;
                }
            }

            Employees emp = SessionController.get();

            if (emp == null) {
                new Alert(Alert.AlertType.ERROR, "Session expired. Please login again.").show();
                return;
            }

            String employeeId = emp.getEmployeeId();

            OrderDAO orderDAO = new OrderDAO();

            Order order = new Order(
                    0,
                    customerId,
                    employeeId,
                    LocalDateTime.now(),
                    total.floatValue(),
                    payment,
                    (appliedVoucher == null ? null : appliedVoucher.getCode()),
                    discountValue.floatValue()
            );

            boolean ok = orderDAO.addOrder(order, items);
            if (!ok) {
                new Alert(Alert.AlertType.ERROR, "Create order failed!").show();
                return;
            }

            new Alert(Alert.AlertType.INFORMATION, "Checkout confirmed!").showAndWait();

            items.clear();
            tfCusPhone.clear();
            close(null);

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error: " + ex.getMessage()).show();
        }
    }

    @FXML
    private void close(ActionEvent event) {
        Stage stage = (Stage) btnClose.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void onSelect(MouseEvent event) {
        CartItemRow selected = tbItems.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        System.out.println("Selected: "
                + selected.productIdProperty().get()
                + " | size=" + selected.sizeProperty().get()
                + " | qty=" + selected.getQuantity());
    }

    @FXML
    private void onVoucherSearch(ActionEvent event) {
        String code = tfVoucher.getText() == null ? "" : tfVoucher.getText().trim();

        if (code.isBlank()) {
            appliedVoucher = null;
            recalcTotals();
            new Alert(Alert.AlertType.INFORMATION, "Voucher cleared.").show();
            return;
        }

        try {
            VoucherDAO dao = new VoucherDAO();

            
            Voucher v = dao.searchVoucherByCode(code);

            if (v == null) {
                appliedVoucher = null;
                recalcTotals();
                new Alert(Alert.AlertType.WARNING, "Invalid / expired voucher code!").show();
                return;
            }

            // check min order
            BigDecimal min = v.getMinOrderValue();
            if (min != null && subTotal.compareTo(min) < 0) {
                appliedVoucher = null;
                recalcTotals();
                new Alert(Alert.AlertType.WARNING,
                        "This voucher requires minimum order: " + nf.format(min) + " đ").show();
                return;
            }

            // apply voucher
            appliedVoucher = v;
            recalcTotals();

            new Alert(Alert.AlertType.INFORMATION,
                    "Voucher applied: " + v.getCode()).show();

        } catch (Exception ex) {
            ex.printStackTrace();
            appliedVoucher = null;
            recalcTotals();
            new Alert(Alert.AlertType.ERROR, "Error: " + ex.getMessage()).show();
        }
    }

    // ========= Inner class for TableView rows =========
    public static class CartItemRow {

        private final StringProperty productId = new SimpleStringProperty();
        private final StringProperty name = new SimpleStringProperty();
        private final StringProperty size = new SimpleStringProperty();
        private final ObjectProperty<BigDecimal> unitPrice = new SimpleObjectProperty<>(BigDecimal.ZERO);
        private final IntegerProperty quantity = new SimpleIntegerProperty(1);

        public CartItemRow(String productId, String name, String size, BigDecimal unitPrice, int quantity) {
            this.productId.set(productId);
            this.name.set(name);
            this.size.set(size);
            this.unitPrice.set(unitPrice == null ? BigDecimal.ZERO : unitPrice);
            this.quantity.set(Math.max(1, quantity));
        }

        public StringProperty productIdProperty() {
            return productId;
        }

        public StringProperty nameProperty() {
            return name;
        }

        public StringProperty sizeProperty() {
            return size;
        }

        public ObjectProperty<BigDecimal> unitPriceProperty() {
            return unitPrice;
        }

        public IntegerProperty quantityProperty() {
            return quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice.get();
        }

        public int getQuantity() {
            return quantity.get();
        }

        public StringProperty unitPriceTextProperty() {

            return new SimpleStringProperty(unitPrice.get() == null ? "0" : unitPrice.get().toPlainString());
        }
    }

    public static List<CartItemRow> fromCartTuples(List<Product> products, List<Product.Size> sizes, List<Integer> qtys) {
        List<CartItemRow> out = new ArrayList<>();
        if (products == null || sizes == null || qtys == null) {
            return out;
        }
        int n = Math.min(products.size(), Math.min(sizes.size(), qtys.size()));
        for (int i = 0; i < n; i++) {
            Product p = products.get(i);
            Product.Size s = sizes.get(i);
            Integer q = qtys.get(i);
            if (p == null || s == null || q == null || q <= 0) {
                continue;
            }
            BigDecimal unit = p.getPrice(s);
            if (unit == null) {
                unit = BigDecimal.ZERO;
            }
            out.add(new CartItemRow(p.getProduct_id(), p.getName(), s.name(), unit, q));
        }
        return out;
    }

    private void onPhoneEnter() {
        String phone = tfCusPhone.getText() == null ? "" : tfCusPhone.getText().trim();
        if (phone.isBlank()) {
            currentCustomerId = 0;
            return;
        }

        CustomersDAO dao = new CustomersDAO();
        int id = dao.upsertAndAddPointsByPhone(phone, total);

        if (id <= 0) {
            new Alert(Alert.AlertType.ERROR, "Cannot create/update customer by phone!").show();
            return;
        }

        currentCustomerId = id;
        new Alert(Alert.AlertType.INFORMATION, "Customer linked. Points updated.").show();
    }
}
