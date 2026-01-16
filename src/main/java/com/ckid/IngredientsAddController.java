package com.ckid;

import dao.IngredientsDAO;
import javafx.event.ActionEvent;
import model.Ingredients;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
 

public class IngredientsAddController {

@FXML private TextField txtId, txtName, txtPrice, txtSupplier, txtSafety;
@FXML private ComboBox<String> txtUnit; // tách riêng và dùng ComboBox
@FXML private DatePicker dpExpiry;
    
    
    @FXML
    public void initialize() {
    // Thêm các lựa chọn vào ComboBox
    txtUnit.getItems().addAll("kg", "lít", "quả", "hộp");

    // Chọn giá trị mặc định (tùy chọn)
    txtUnit.getSelectionModel().selectFirst();
}

    @FXML
        private void handleSave(ActionEvent event) {

        // ID: INGXX
        if (!txtId.getText().matches("ING\\d{3}")) {
            showAlert("Ingredient ID phải theo dạng ING001, ING002,ING123,...");
            return;
        }

        // PRICE
        double price;
        try {
            price = Double.parseDouble(txtPrice.getText());
            if (price < 0) {
                showAlert("Unit price không được âm");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Unit price phải là số");
            return;
        }

        // STOCK
        int stock;
        try {
            stock = Integer.parseInt(txtSafety.getText());
            if (stock < 0) {
                showAlert("Safety stock không được âm");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Safety stock phải là số nguyên");
            return;
        }

        Ingredients i = new Ingredients();
        i.setIngredient_id(txtId.getText());
        i.setName(txtName.getText());
        i.setUnit(txtUnit.getValue());
        i.setUnit_price(price);
        i.setSupplier(txtSupplier.getText());
        i.setExpiry_date(dpExpiry.getValue());
        i.setSafety_stock(stock);
     

        new IngredientsDAO().insertIngredient(i);
        ((Stage) txtId.getScene().getWindow()).close();
    }


    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    private void handleCancel(ActionEvent event) { // Thêm 'ActionEvent event
    // để đóng cửa sổ khi nhấn Cancel
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
}
}

