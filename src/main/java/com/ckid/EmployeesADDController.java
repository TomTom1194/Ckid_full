package com.ckid;

import dao.EmployeeDAO;
import model.Employees;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.math.BigDecimal;

public class EmployeesADDController {

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private DatePicker hireDatePicker;
    @FXML private TextField salaryField;
    @FXML private TextField userField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordTextField;
    @FXML private ImageView employeeImageView;

    private File selectedImageFile;
    private final EmployeeDAO dao = new EmployeeDAO();

    // ================= INIT =================
    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("ADMIN", "LEADER", "STAFF");
        statusComboBox.getItems().addAll("ACTIVE", "INACTIVE");
        statusComboBox.setValue("ACTIVE");
    }

    // ================= CHOOSE IMAGE =================
    @FXML
    private void ChooseImage(ActionEvent e) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fc.showOpenDialog(idField.getScene().getWindow());
        if (file != null) {
            selectedImageFile = file;
            employeeImageView.setImage(new Image(file.toURI().toString()));
        }
    }

    // ================= SAVE =================
    @FXML
    private void SaveEmployee(ActionEvent e) {
        if (!validate()) return;

        Employees emp = new Employees(
            idField.getText().trim(),
            nameField.getText().trim(),
            selectedImageFile.getAbsolutePath(),
            roleComboBox.getValue(),
            phoneField.getText().trim(),
            emailField.getText().trim(),
            hireDatePicker.getValue(),
            new BigDecimal(salaryField.getText().trim()),
            statusComboBox.getValue(),
            userField.getText().trim(),
            passwordField.getText().trim()
        );

        if (dao.addEmployee(emp)) {
            alert("Employee added successfully");
            close();
        } else {
            alert("Add employee failed");
        }
    }

    // ================= VALIDATE =================
    private boolean validate() {

        String id = idField.getText().trim();
        if (!id.matches("EMP\\d{3}")) {
            alert("Employee ID must be EMP + 3 digits (e.g. EMP001)");
            return false;
        }

        if (dao.isEmployeeIdExists(id)) {
            alert("Employee ID already exists");
            return false;
        }

        if (nameField.getText().isBlank()) {
            alert("Name cannot be empty");
            return false;
        }

        if (roleComboBox.getValue() == null) {
            alert("Please select role");
            return false;
        }

        if (!phoneField.getText().matches("\\d{10,11}")) {
            alert("Phone must be 10–11 digits");
            return false;
        }

        if (!emailField.getText().matches("^[A-Za-z0-9._%+-]+@ckid\\.com$")) {
            alert("Email must end with @ckid.com");
            return false;
        }

        if (hireDatePicker.getValue() == null) {
            alert("Hire date is required");
            return false;
        }

        if (userField.getText().isBlank()) {
            alert("User cannot be empty");
            return false;
        }

        if (passwordField.getText().length() < 6) {
            alert("Password must be at least 6 characters");
            return false;
        }

        try {
            BigDecimal sal = new BigDecimal(salaryField.getText());
            if (sal.compareTo(BigDecimal.ZERO) <= 0) {
                alert("Salary must be greater than 0");
                return false;
            }
        } catch (Exception e) {
            alert("Salary must be a number");
            return false;
        }

        if (selectedImageFile == null) {
            alert("Employee image is required");
            return false;
        }

        return true;
    }

    // ================= PASSWORD TOGGLE =================
    @FXML
    private void togglePassword() {
        if (passwordField.isVisible()) {
            passwordTextField.setText(passwordField.getText());
            passwordTextField.setVisible(true);
            passwordField.setVisible(false);
        } else {
            passwordField.setText(passwordTextField.getText());
            passwordField.setVisible(true);
            passwordTextField.setVisible(false);
        }
    }

    // ================= CLOSE =================
    @FXML
    private void Close(ActionEvent e) {
        close();
    }

    private void close() {
        ((Stage) idField.getScene().getWindow()).close();
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }
}
