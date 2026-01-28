package com.ckid;

import dao.IngredientsDAO;
import dao.NotificationDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Ingredients;

public class IngredientImportController {

    @FXML
    private TextField txtIngredientId;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtUnit;
    @FXML
    private TextField txtQuantity;

    private Ingredients selected;
//    private static final String EMPLOYEE_DEFAULT = "EMP001";

    @FXML
    private Button btnConfirm;
    @FXML
    private Button btnCancel;

    public void setIngredient(Ingredients ing) {
        this.selected = ing;
        txtIngredientId.setText(ing.getIngredient_id());
        txtName.setText(ing.getName());
        txtUnit.setText(ing.getUnit());
        txtQuantity.requestFocus();

        lockReadonly(txtIngredientId);
        lockReadonly(txtName);
        lockReadonly(txtUnit);

        txtQuantity.setEditable(true);
        txtQuantity.setFocusTraversable(true);
    }

    private void lockReadonly(TextField tf) {
        tf.setEditable(false);
        tf.setFocusTraversable(false);
        tf.setMouseTransparent(true);
    }

    @FXML
    private void onConfirm(ActionEvent event) {
        if (selected == null) {
            showError("Bạn chưa chọn nguyên liệu.");
            return;
        }

        String empId = SessionController.get().getEmployeeId();
        if (empId == null || empId.isBlank()) {
            showError("Bạn chưa đăng nhập. Vui lòng đăng nhập lại.");
            return;
        }

        String raw = txtQuantity.getText() == null ? "" : txtQuantity.getText().trim();
        if (raw.isEmpty()) {
            showError("Vui lòng nhập số lượng.");
            return;
        }

        raw = raw.replace(",", ".");
        if (raw.contains(".")) {
            showError("Số lượng nhập phải là số nguyên (vd: 1, 2, 10).");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(raw);
        } catch (Exception e) {
            showError("Số lượng nhập không hợp lệ (vd: 1, 2, 10).");
            return;
        }

        if (qty <= 0) {
            showError("Số lượng nhập phải > 0.");
            return;
        }

        IngredientsDAO dao = new IngredientsDAO();
        boolean ok = dao.importStock(selected.getIngredient_id(), qty, empId);

        if (!ok) {
            showError("Import thất bại. Không tìm thấy nguyên liệu hoặc lỗi DB.");
            return;
        }

        // 🔔 INSERT NOTIFICATION
        new NotificationDAO().insert(
                "IN",
                "Nhập kho",
                "Đã nhập " + qty + " " + selected.getUnit() + " " + selected.getName()
                + " (" + selected.getIngredient_id() + ")",
                selected.getIngredient_id()
        );

        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) txtIngredientId.getScene().getWindow();
        stage.close();
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    @FXML
    private void onCancel(ActionEvent event) {
        closeWindow();
    }
}
