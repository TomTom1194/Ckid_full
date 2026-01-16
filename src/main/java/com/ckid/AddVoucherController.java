/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import dao.VoucherDAO;
import model.Voucher;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class AddVoucherController {

    @FXML
    private TextField txtCode;

    @FXML
    private TextField txtDescription;

    @FXML
    private ComboBox<String> cboType;

    @FXML
    private TextField txtDiscount;

    @FXML
    private TextField txtMinOrder;

    @FXML
    private DatePicker dpStart;

    @FXML
    private DatePicker dpEnd;
    
    private VoucherDAO dao = new VoucherDAO();

    @FXML
    public void initialize() {
        cboType.getItems().addAll("PERCENT", "AMOUNT");
    }

    @FXML
    private void handleSave() {

        if (!validate()) {
            return;
        }

        String code = txtCode.getText().trim();

        // 🚫 CHỐNG TRÙNG CODE
        if (dao.existsByCode(code)) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "Voucher code already exists!"
            ).show();
            return;
        }

        try {
            Voucher v = new Voucher();
            v.setCode(code);
            v.setDescription(txtDescription.getText().trim());
            v.setDiscountType(cboType.getValue());
            v.setDiscountValue(new BigDecimal(txtDiscount.getText().trim()));
            v.setMinOrderValue(new BigDecimal(txtMinOrder.getText().trim()));
            v.setStartDate(dpStart.getValue().atTime(0, 0));
            v.setEndDate(dpEnd.getValue().atTime(23, 59));

            if (dao.insert(v)) {
                close();
            } else {
                new Alert(Alert.AlertType.ERROR, "Insert failed").show();
            }

        } catch (NumberFormatException e) {
            new Alert(
                    Alert.AlertType.ERROR,
                    "Discount / Min Order must be number"
            ).show();
        }
    }

    @FXML
    private void handleCancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) txtCode.getScene().getWindow();
        stage.close();
    }

    private boolean validate() {
        if (txtCode.getText().isBlank()
                || cboType.getValue() == null
                || dpStart.getValue() == null
                || dpEnd.getValue() == null) {

            new Alert(Alert.AlertType.WARNING,
                    "Please fill all required fields").show();
            return false;
        }
        return true;
    }
}
