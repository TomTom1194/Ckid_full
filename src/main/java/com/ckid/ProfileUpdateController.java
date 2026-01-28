package com.ckid;

import dao.EmployeeDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import model.Employees;

public class ProfileUpdateController {

    @FXML
    private PasswordField oldPassField;

    @FXML
    private PasswordField newPassField;

    @FXML
    private PasswordField confirmPassField;

    @FXML
    private Label errorLabel;

    private final EmployeeDAO dao = new EmployeeDAO();

    @FXML
    private void handleChangePassword() {

        Employees emp = SessionController.get();
        if (emp == null) {
            return;
        }

        String oldPass = oldPassField.getText().trim();
        String newPass = newPassField.getText().trim();
        String confirmPass = confirmPassField.getText().trim();

        // ===== VALIDATE =====
        if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            errorLabel.setText("Please fill all fields");
            return;
        }

        // ❌ KHÔNG so sánh với emp.getPassword()
        if (!dao.checkPassword(emp.getEmployeeId(), oldPass)) {
            errorLabel.setText("Old password is incorrect");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            errorLabel.setText("Password confirmation does not match");
            return;
        }

        if (newPass.length() < 6) {
            errorLabel.setText("Password must be at least 6 characters");
            return;
        }

        // ===== UPDATE DB =====
        boolean ok = dao.updatePassword(emp.getEmployeeId(), newPass);
        if (!ok) {
            errorLabel.setText("Update failed");
            return;
        }

        // ✅ CẬP NHẬT SESSION (nếu có dùng)
        emp.setPassword(newPass);

        ((Stage) oldPassField.getScene().getWindow()).close();
    }

    @FXML
    private void handleClose() {
        ((Stage) oldPassField.getScene().getWindow()).close();
    }
}
