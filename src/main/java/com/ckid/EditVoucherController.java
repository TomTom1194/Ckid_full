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

public class EditVoucherController {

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

    private Voucher voucher;

    
    private Runnable onUpdated;
    
    private VoucherDAO dao = new VoucherDAO();

    @FXML
    public void initialize() {
        cboType.getItems().addAll("PERCENT", "AMOUNT");
    }

    public void setVoucher(Voucher v) {
        this.voucher = v;

        txtCode.setText(v.getCode());
        txtDescription.setText(v.getDescription());
        cboType.setValue(v.getDiscountType());
        txtDiscount.setText(v.getDiscountValue().toString());
        txtMinOrder.setText(v.getMinOrderValue().toString());

        if (v.getStartDate() != null) {
            dpStart.setValue(v.getStartDate().toLocalDate());
        }

        if (v.getEndDate() != null) {
            dpEnd.setValue(v.getEndDate().toLocalDate());
        }
    }

    public void setOnUpdated(Runnable onUpdated) {
        this.onUpdated = onUpdated;
    }

    @FXML
    private void handleUpdate() {

        if (!validate()) {
            return;
        }

        voucher.setDescription(txtDescription.getText().trim());
        voucher.setDiscountType(cboType.getValue());
        voucher.setDiscountValue(new BigDecimal(txtDiscount.getText().trim()));
        voucher.setMinOrderValue(new BigDecimal(txtMinOrder.getText().trim()));
        voucher.setStartDate(dpStart.getValue().atStartOfDay());
        voucher.setEndDate(dpEnd.getValue().atTime(23, 59, 59));

        if (dao.update(voucher)) {

            
            if (onUpdated != null) {
                onUpdated.run();
            }

            close();
        } else {
            new Alert(Alert.AlertType.ERROR, "Update failed").show();
        }
    }

    @FXML
    private void handleCancel() {
        close();
    }

    private boolean validate() {
        if (cboType.getValue() == null
                || txtDiscount.getText().isBlank()
                || txtMinOrder.getText().isBlank()
                || dpStart.getValue() == null
                || dpEnd.getValue() == null) {

            new Alert(Alert.AlertType.WARNING,
                    "Please fill all required fields").show();
            return false;
        }
        return true;
    }

    private void close() {
        ((Stage) txtCode.getScene().getWindow()).close();
    }
}
