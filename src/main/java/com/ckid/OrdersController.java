package com.ckid;

import dao.OrderDAO;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import model.Order;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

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
    private DatePicker dpOrderDate_from;

    @FXML
    private DatePicker dpOrderDate_to;

    @FXML
    private Label lalTotal;

    @FXML
    private Label lblPage;

    private final OrderDAO orderDAO = new OrderDAO();

    private int pageSize = 10;
    private int currentPage = 1;
    @FXML
    private Label lblorderID;
    @FXML
    private Label lblTotalamount;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupColumns();
        setupDateFilter();

        // load lần đầu: chưa chọn ngày => lấy all
        loadOrders(null, null);
    }

    private void setupColumns() {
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
        dpOrderDate_from.valueProperty().addListener((obs, oldVal, newVal) -> {
            currentPage = 1;
            loadOrders(dpOrderDate_from.getValue(), dpOrderDate_to.getValue());
        });

        dpOrderDate_to.valueProperty().addListener((obs, oldVal, newVal) -> {
            currentPage = 1;
            loadOrders(dpOrderDate_from.getValue(), dpOrderDate_to.getValue());
        });
    }

    private void loadOrders(LocalDate fromDate, LocalDate toDate) {

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            LocalDate tmp = fromDate;
            fromDate = toDate;
            toDate = tmp;
        }

        ObservableList<Order> list = orderDAO.findByDateRange(fromDate, toDate);
        tbOrders.setItems(list);

        int total = orderDAO.countByDateRange(fromDate, toDate);
        lalTotal.setText("Total: " + total + " orders");

        int totalPages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
        lblPage.setText("Page " + currentPage + "/" + totalPages);
    }

    @FXML
    private void ViewDetail(ActionEvent event) {
        Order selected = tbOrders.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Choose 1 order", ButtonType.OK).showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/order_detail.fxml"));
            Parent root = loader.load();

            
            Order_detailController c = loader.getController();
            c.setOrder(selected);

            Stage dialog = new Stage();
            dialog.setTitle("Order Detail #" + selected.getOrder_id());
            dialog.initModality(Modality.WINDOW_MODAL);

            Window owner = tbOrders.getScene().getWindow();
            dialog.initOwner(owner);

            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            dialog.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Can not open.", ButtonType.OK).showAndWait();
        }
    }

//    @FXML
//    private void onDelete(ActionEvent event) {
//
//        Order selected = tbOrders.getSelectionModel().getSelectedItem();
//        if (selected == null) {
//            new Alert(Alert.AlertType.WARNING,
//                    "Select Order",
//                    ButtonType.OK).showAndWait();
//            return;
//        }
//
//        Alert confirm = new Alert(
//                Alert.AlertType.CONFIRMATION,
//                "Are you sure delete #" + selected.getOrder_id(),
//                 ButtonType.YES, ButtonType.NO
//        );
//
//        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
//            return;
//        }
//
//        boolean success = orderDAO.deleteOrder(selected.getOrder_id());
//
//        if (success) {
//            new Alert(Alert.AlertType.INFORMATION,
//                    "Delete Successful",
//                    ButtonType.OK).showAndWait();
//
//            loadOrders(dpOrderDate_from.getValue(), dpOrderDate_to.getValue());
//
//        } else {
//            new Alert(Alert.AlertType.ERROR,
//                    "Delete Successful",
//                    ButtonType.OK).showAndWait();
//        }
//    }
    @FXML
    private void onSelected(MouseEvent event) {
        Order selected = tbOrders.getSelectionModel().getSelectedItem();

        if (selected == null) {
            lblorderID.setText("");
            lblTotalamount.setText("");
            return;
        }

        lblorderID.setText(String.valueOf("order_id: "+selected.getOrder_id()));
        lblTotalamount.setText(String.valueOf("Total Amount: "+selected.getTotal_amount()));
    }

}
