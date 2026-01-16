package com.ckid;

import dao.EmployeeDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Employees;

public class EmployeesLoginLogoutController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    public static Employees loggedEmployee;

    private final EmployeeDAO dao = new EmployeeDAO();

    @FXML
    private void handleLogin(ActionEvent e) {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter username & password");
            return;
        }

        Employees emp = dao.login(user, pass);
        if (emp != null) {
            loggedEmployee = emp;
            ((Stage) usernameField.getScene().getWindow()).close();
        } else {
            errorLabel.setText("Wrong username or password");
        }
    }
}
