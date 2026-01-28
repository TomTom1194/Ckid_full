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

public class IngredientExportController {

    @FXML
    private TextField txtIngredientId;
    @FXML
    private TextField txtName;
    @FXML
    private TextField txtUnit;
//    @FXML
//    private TextField txtEmployee;
    @FXML
    private TextField txtQuantity;

    private Ingredients selected;
    private String EMPLOYEE_DEFAULT = "EMP001";
    @FXML
    private Button btnConfirm;
    @FXML
    private Button btnCancel;

    @FXML
    public void initialize() {
        System.out.println("initialize controller: " + this);
    }

    public void setIngredient(Ingredients ing) {
        System.out.println("setIngredient called: " + ing);

        this.selected = ing;

        txtIngredientId.setText(ing.getIngredient_id());
        txtName.setText(ing.getName());
        txtUnit.setText(ing.getUnit());

//        txtEmployee.setText(EMPLOYEE_DEFAULT);

        lockReadonly(txtIngredientId);
        lockReadonly(txtName);
        lockReadonly(txtUnit);
//        lockReadonly(txtEmployee);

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
            showError("Vui lòng nhập số lượng xuất.");
            return;
        }

        raw = raw.replace(",", ".");
        if (raw.contains(".")) {
            showError("Số lượng xuất phải là số nguyên (vd: 1, 2, 10).");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(raw);
        } catch (Exception e) {
            showError("Số lượng xuất không hợp lệ (vd: 1, 2, 10).");
            return;
        }

        if (qty <= 0) {
            showError("Số lượng xuất phải > 0.");
            return;
        }

        int stockNow = selected.getStock();
        if (qty > stockNow) {
            showError("Không thể xuất nhiều hơn tồn kho.\nTồn hiện tại: " + stockNow);
            return;
        }

        IngredientsDAO dao = new IngredientsDAO();
        IngredientsDAO.ExportResult result = dao.exportStock(selected.getIngredient_id(), qty, empId);

        if (!result.success) {
            showError(result.message == null ? "Export thất bại." : result.message);
            return;
        }

        int remain = (int) result.remaining;

        int threshold = selected.getSafety_stock();
        if (remain <= threshold) {
            Alert w = new Alert(Alert.AlertType.WARNING);
            w.setHeaderText("Cảnh báo tồn kho thấp");
            w.setContentText("Còn lại: " + remain + " " + selected.getUnit()
                    + "\nNgưỡng cảnh báo: " + threshold
                    + "\nĐề nghị nhập thêm nguyên liệu.");
            w.showAndWait();
        }

        // 🔔 Notification: xuất kho
        new NotificationDAO().insert(
                "OUT",
                "Xuất kho",
                "Đã xuất " + qty + " " + selected.getUnit() + " " + selected.getName()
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
