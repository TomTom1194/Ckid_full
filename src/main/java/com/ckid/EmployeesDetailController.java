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

public class EmployeesDetailController {

    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private DatePicker hireDatePicker;
    @FXML private TextField salaryField;
    @FXML private ComboBox<String> statusComboBox;
    @FXML private TextField userField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordTextField;

    @FXML private ImageView employeeImageView;
    @FXML private Button updateButton;

    // ⚠️ PHẢI TRÙNG fx:id TRONG FXML
    @FXML private Button chooseImageButton;

    private File selectedImageFile;
    private String oldEmployeeId;

    private final EmployeeDAO dao = new EmployeeDAO();

    // ================= INIT =================
    @FXML
    public void initialize() {
        roleComboBox.getItems().addAll("ADMIN", "LEADER", "STAFF");
        statusComboBox.getItems().addAll("ACTIVE", "INACTIVE");
    }

    // ================= SET DATA =================
    public void setEmployee(Employees emp, boolean isUpdate) {

        oldEmployeeId = emp.getEmployeeId();

        idField.setText(emp.getEmployeeId());
        nameField.setText(emp.getFullName());
        roleComboBox.setValue(emp.getRole());
        phoneField.setText(emp.getPhone());
        emailField.setText(emp.getEmail());
        hireDatePicker.setValue(emp.getHireDate());
        salaryField.setText(emp.getSalary().toString());
        statusComboBox.setValue(emp.getStatus());
        userField.setText(emp.getUser());
        passwordField.setText(emp.getPassword());

        if (emp.getImagePath() != null && !emp.getImagePath().isBlank()) {
            employeeImageView.setImage(
                new Image(new File(emp.getImagePath()).toURI().toString())
            );
        }

        // ===== VIEW MODE =====
        if (!isUpdate) {
            idField.setDisable(true);
            nameField.setDisable(true);
            roleComboBox.setDisable(true);
            phoneField.setDisable(true);
            emailField.setDisable(true);
            hireDatePicker.setDisable(true);
            salaryField.setDisable(true);
            statusComboBox.setDisable(true);
            userField.setDisable(true);
            passwordField.setDisable(true);

            chooseImageButton.setDisable(true);
            updateButton.setVisible(false);
        }
    }

    // ================= CHOOSE IMAGE =================
    @FXML
    private void chooseImage(ActionEvent e) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter(
                "Image Files", "*.png", "*.jpg", "*.jpeg"
            )
        );

        File file = fc.showOpenDialog(idField.getScene().getWindow());
        if (file != null) {
            selectedImageFile = file;
            employeeImageView.setImage(new Image(file.toURI().toString()));
        }
    }

    // ================= UPDATE =================
    @FXML
    private void UpdateEmployee(ActionEvent e) {

        if (!validateUpdate()) return;

        String imagePath = (selectedImageFile != null)
                ? selectedImageFile.getAbsolutePath()
                : dao.getImagePathById(oldEmployeeId);

        Employees emp = new Employees(
                idField.getText().trim(),
                nameField.getText().trim(),
                imagePath,
                roleComboBox.getValue(),
                phoneField.getText().trim(),
                emailField.getText().trim(),
                hireDatePicker.getValue(),
                new BigDecimal(salaryField.getText().trim()),
                statusComboBox.getValue(),
                userField.getText().trim(),
                passwordField.getText().trim()
        );

        if (dao.updateEmployee(oldEmployeeId, emp)) {
            alert("Update thành công");
            close();
        } else {
            alert("Update thất bại");
        }
    }

    // ================= VALIDATE =================
    private boolean validateUpdate() {

        if (!idField.getText().matches("EMP\\d{3}")) {
            alert("Employee ID phải dạng EMP001");
            return false;
        }
        if (nameField.getText().isBlank()) {
            alert("Name không được trống");
            return false;
        }
        if (roleComboBox.getValue() == null) {
            alert("Chọn role");
            return false;
        }
        if (!phoneField.getText().matches("\\d{10,11}")) {
            alert("Phone 10–11 số");
            return false;
        }
        if (!emailField.getText().matches("^[A-Za-z0-9._%+-]+@ckid\\.com$")) {
            alert("Email phải @ckid.com");
            return false;
        }
        if (hireDatePicker.getValue() == null) {
            alert("Chọn ngày vào làm");
            return false;
        }
        if (userField.getText().isBlank()) {
            alert("User không được trống");
            return false;
        }
        if (passwordField.getText().length() < 6) {
            alert("Password >= 6 ký tự");
            return false;
        }
        try {
            new BigDecimal(salaryField.getText());
        } catch (Exception e) {
            alert("Salary phải là số");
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
    private void Cancel(ActionEvent e) {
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
