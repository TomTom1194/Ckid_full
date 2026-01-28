package com.ckid;

import dao.IngredientsDAO;
import dao.NotificationDAO;
import javafx.event.ActionEvent;
import model.Ingredients;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class IngredientsAddController {

    
    @FXML
    private TextField txtName, txtPrice, txtSupplier, txtSafety;
    @FXML
    private ComboBox<String> txtUnit;
    @FXML
    private DatePicker dpExpiry;

    private final IngredientsDAO dao = new IngredientsDAO();

    @FXML
    public void initialize() {
        txtUnit.getItems().addAll("kg", "lít", "quả", "hộp");
        txtUnit.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleSave(ActionEvent event) {

        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        if (name.isEmpty()) {
            showAlert("Tên nguyên liệu không được để trống");
            return;
        }

        String supplier = txtSupplier.getText() == null ? "" : txtSupplier.getText().trim();
        if (supplier.isEmpty()) {
            showAlert("Nhà cung cấp không được để trống");
            return;
        }

        // ✅ Check trùng theo (name + supplier)
        if (dao.existsByNameAndSupplier(name, supplier)) {
            showAlert("Nguyên liệu đã tồn tại (trùng TÊN và NHÀ CUNG CẤP)!");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
            if (price < 0) {
                showAlert("Unit price không được âm");
                return;
            }
        } catch (Exception e) {
            showAlert("Unit price phải là số");
            return;
        }

        int safety;
        try {
            safety = Integer.parseInt(txtSafety.getText().trim());
            if (safety < 0) {
                showAlert("Safety stock không được âm");
                return;
            }
        } catch (Exception e) {
            showAlert("Safety stock phải là số nguyên");
            return;
        }

        String newId = dao.generateNextIngredientId();

        Ingredients i = new Ingredients();
        i.setIngredient_id(newId);
        i.setName(name);
        i.setUnit(txtUnit.getValue());
        i.setUnit_price(price);
        i.setSupplier(txtSupplier.getText());
        i.setExpiry_date(dpExpiry.getValue());
        i.setSafety_stock(safety);

        boolean ok = dao.insertIngredient(i);
        if (!ok) {
            showAlert("Insert ingredient failed!");
            return;
        }

        // 🔔 INSERT NOTIFICATION
        new NotificationDAO().insert(
                "ADD_INGREDIENT",
                "New Ingredient Added",
                "Added " + newId + " - " + name,
                newId
        );

        ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}
