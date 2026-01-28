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

    private TextField idField;
    @FXML
    private TextField nameField;
    @FXML
    private ComboBox<String> roleComboBox;
    @FXML
    private ComboBox<String> statusComboBox;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField emailField;
    @FXML
    private DatePicker hireDatePicker;
    @FXML
    private TextField salaryField;
    @FXML
    private TextField userField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordTextField;
    @FXML
    private ImageView employeeImageView;

    private File selectedImageFile;
    private final EmployeeDAO dao = new EmployeeDAO();
    @FXML
    private Button btnClose;
    @FXML
    private Button btnChooseImage;

    // ================= INIT =================
    public void initialize() {
        roleComboBox.getItems().addAll("LEADER", "STAFF");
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
        Stage stage = (Stage) btnChooseImage.getScene().getWindow();
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            selectedImageFile = file;
            employeeImageView.setImage(new Image(file.toURI().toString()));
        }
    }

    // ================= SAVE =================
    @FXML
    private void SaveEmployee(ActionEvent e) {
        if (!validate()) {
            return;
        }

        String newId = dao.generateNextEmployeeId();

        Employees emp = new Employees(
                newId,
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
        Stage stage = (Stage) btnClose.getScene().getWindow();
        stage.close();
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.show();
    }
}
