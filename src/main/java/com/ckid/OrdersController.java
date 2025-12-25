package com.ckid;

import dao.OrderDAO;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Order;

public class OrdersController implements Initializable {

    @FXML
    private TableView<Order> tbOrders;

    @FXML
    private TableColumn<Order, Integer> col_orderid;
    @FXML
    private TableColumn<Order, Integer> col_customerid;
    @FXML
    private TableColumn<Order, String> col_employee_id;
    @FXML
    private TableColumn<Order, LocalDateTime> col_order_date;
    @FXML
    private TableColumn<Order, String> col_vouchercode;
    @FXML
    private TableColumn<Order, Float> col_discountvalue;
    @FXML
    private TableColumn<Order, Float> col_totalamount;
    @FXML
    private TableColumn<Order, String> col_paymentmethod;

    @FXML
    private DatePicker dpOrderDate;

    @FXML
    private Label lalTotal;

    @FXML
    private Label lblPage;

    private final OrderDAO orderDAO = new OrderDAO();

    // Nếu sau này bạn có phân trang thật, đổi 2 biến này
    private int pageSize = 10;
    private int currentPage = 1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        setupDateFilter();
        loadOrders(null);
        System.out.println(tbOrders);
        System.out.println(col_orderid);
    }

    private void setupColumns() {
        // property name phải khớp getter trong Order: getOrder_id(), getCustomer_id()...
        col_orderid.setCellValueFactory(new PropertyValueFactory<>("order_id"));
        col_customerid.setCellValueFactory(new PropertyValueFactory<>("customer_id"));
        col_employee_id.setCellValueFactory(new PropertyValueFactory<>("employee_id"));
        col_order_date.setCellValueFactory(new PropertyValueFactory<>("order_date"));
        col_vouchercode.setCellValueFactory(new PropertyValueFactory<>("voucher_code"));
        col_discountvalue.setCellValueFactory(new PropertyValueFactory<>("discount_value"));
        col_totalamount.setCellValueFactory(new PropertyValueFactory<>("total_amount"));
        col_paymentmethod.setCellValueFactory(new PropertyValueFactory<>("payment_method"));
    }

    private void setupDateFilter() {
        // Khi chọn ngày -> load lại
        dpOrderDate.valueProperty().addListener((obs, oldVal, newVal) -> {
            currentPage = 1;
            loadOrders(newVal);
        });
    }

    private void loadOrders(LocalDate filterDate) {
        ObservableList<Order> list = orderDAO.findByDate(filterDate);
        tbOrders.setItems(list);

        int total = orderDAO.countByDate(filterDate);
        lalTotal.setText("Tổng: " + total + " đơn");

        // Vì hiện tại chưa có phân trang thật trong UI, cứ hiển thị 1/1
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
        lblPage.setText("Trang " + currentPage + "/" + totalPages);
    }
}
