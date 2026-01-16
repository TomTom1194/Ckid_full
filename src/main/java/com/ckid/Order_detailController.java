package com.ckid;

import dao.Order_detailDAO;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Order;
import model.OrderItem;

public class Order_detailController {

    @FXML private Label lblOrderId;
    @FXML private Label lblOrderDate;
    @FXML private Label lblTotal;
    @FXML private Label lblDiscount;

    @FXML private TableView<OrderItem> tbItems;
    @FXML private TableColumn<OrderItem, String> colProductId;
    @FXML private TableColumn<OrderItem, String> colName;
    @FXML private TableColumn<OrderItem, String> colSize;
    @FXML private TableColumn<OrderItem, BigDecimal> colUnitPrice;
    @FXML private TableColumn<OrderItem, Integer> colQuantity;

    private  Order_detailDAO dao = new Order_detailDAO();
    private  DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    
    @FXML
    private void initialize() {
        colProductId.setCellValueFactory(new PropertyValueFactory<>("product_id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name_product"));
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unit_price"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
    }

    public void setOrder(Order order) {
        if (order == null) return;

        lblOrderId.setText(String.valueOf(order.getOrder_id()));
        lblOrderDate.setText(order.getOrder_date() != null ? order.getOrder_date().format(fmt) : "-");

        
        ObservableList<OrderItem> items = dao.findItemsByOrderId(order.getOrder_id());
        tbItems.setItems(items);

        
        BigDecimal discount = BigDecimal.valueOf(order.getDiscount_value()); 
        

        lblDiscount.setText(discount.toString());

        
        BigDecimal itemsTotal = dao.calcItemsTotal(order.getOrder_id()); 
        BigDecimal total = itemsTotal.subtract(discount);
        if (total.compareTo(BigDecimal.ZERO) < 0) total = BigDecimal.ZERO; 

        lblTotal.setText(total.toString());
    }

    @FXML
    private void close(ActionEvent event) {
        Stage s = (Stage) ((Node) event.getSource()).getScene().getWindow();
        s.close();
    }
}
