package com.ckid;

import dao.EmployeeDAO;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Employees;

public class EmployeesLoginLogoutController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private final EmployeeDAO dao = new EmployeeDAO();

    @FXML
    private void handleLogin(ActionEvent e) {
        Employees emp = dao.login(
                usernameField.getText(),
                passwordField.getText()
        );

        if (emp == null) {
            errorLabel.setText("Wrong username or password");
            return;
        }

        
        SessionController.set(emp);

        ((Stage) usernameField.getScene().getWindow()).close();
    }

}
