package com.ckid;

import dao.IngredientsDAO;
import model.Ingredients;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class IngredientsDetailController {

    @FXML
    private TextField idField, nameField, priceField, supplierField, stockField;
    @FXML
    private ComboBox<String> unitComboBox;
    @FXML
    private DatePicker expiryDatePicker;
    @FXML
    private Button updateButton;

    private Ingredients ingredient;
    private boolean viewOnly = false;
    @FXML
    private TextField stock;

    public void initialize() {
        unitComboBox.getItems().addAll("kg", "lít", "quả", "hộp");
    }

    public void setIngredient(Ingredients i) {
        this.ingredient = i;

        idField.setText(i.getIngredient_id());
        idField.setDisable(true);

        nameField.setText(i.getName());
        unitComboBox.setValue(i.getUnit());
        priceField.setText(String.valueOf(i.getUnit_price()));
        supplierField.setText(i.getSupplier());
        expiryDatePicker.setValue(i.getExpiry_date());
        stockField.setText(String.valueOf(i.getSafety_stock()));
        stock.setText(String.valueOf(i.getStock()));
//        stockField.setDisable(true);
        stock.setDisable(true);
    }

    public void setViewOnly(boolean b) {
        viewOnly = b;

        nameField.setDisable(true);
        unitComboBox.setDisable(true);
        priceField.setDisable(true);
        supplierField.setDisable(true);
        expiryDatePicker.setDisable(true);
        stockField.setDisable(true);
        stock.setDisable(true);
        updateButton.setVisible(!b);
    }

    @FXML
    private void updateIngredient() {
        if (!validateInput()) {
            return;
        }

        ingredient.setName(nameField.getText());
        ingredient.setUnit(unitComboBox.getValue());
        ingredient.setUnit_price(Double.parseDouble(priceField.getText()));
        ingredient.setSupplier(supplierField.getText());
        ingredient.setExpiry_date(expiryDatePicker.getValue());
        ingredient.setSafety_stock(Integer.parseInt(stockField.getText().trim()));


        new IngredientsDAO().updateIngredient(ingredient);
        close();
    }

    @FXML
    private void close() {
        ((Stage) idField.getScene().getWindow()).close();
    }

    // ================== VALIDATION ==================
    private boolean validateInput() {

        
        try {
            double price = Double.parseDouble(priceField.getText());
            if (price < 0) {
                showAlert("Unit price không được âm");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Unit price phải là số");
            return false;
        }

        
        try {
            int stock = Integer.parseInt(stockField.getText());
            if (stock < 0) {
                showAlert("Safety stock không được âm");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Safety stock phải là số nguyên");
            return false;
        }

        return true;
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

}
