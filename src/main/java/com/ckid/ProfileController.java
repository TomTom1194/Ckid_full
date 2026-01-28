package com.ckid;

import dao.EmployeeDAO;
import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.stage.FileChooser;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import model.Employees;

public class ProfileController implements Initializable {

    @FXML
    private ImageView imgAvatar;
    @FXML
    private Label lblId;
    @FXML
    private Label lblName;
    @FXML
    private Label lblRole;
    @FXML
    private Label lblPhone;
    @FXML
    private Label lblEmail;
    @FXML
    private Label lblHireDate;
    @FXML
    private Label lblSalary;
    @FXML
    private Label lblStatus;
    @FXML
    private Label lblUser;
    @FXML
    private Label lblPassword;

    
    private final EmployeeDAO dao = new EmployeeDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadProfile();
    }

    private void loadProfile() {
        Employees emp = SessionController.get();
        if (emp == null) {
            return;
        }

        lblId.setText(emp.getEmployeeId());
        lblName.setText(emp.getFullName());
        lblRole.setText(emp.getRole());
        lblPhone.setText(emp.getPhone());
        lblEmail.setText(emp.getEmail());
        lblStatus.setText(emp.getStatus());
        lblUser.setText(emp.getUser());
        lblPassword.setText("********");

        if (emp.getHireDate() != null) {
            lblHireDate.setText(
                    emp.getHireDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            );
        }

        if (emp.getSalary() != null) {
            lblSalary.setText(emp.getSalary().toString());
        }

        if (emp.getImagePath() != null && !emp.getImagePath().isEmpty()) {
            imgAvatar.setImage(new Image("file:" + emp.getImagePath(), true));
        }
    }

    // ================== CHANGE AVATAR ==================
    @FXML
    private void handleChangeAvatar() {
        Employees emp = SessionController.get();
        if (emp == null) {
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose avatar");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Image Files", "*.png", "*.jpg", "*.jpeg"
                )
        );

        File file = chooser.showOpenDialog(imgAvatar.getScene().getWindow());
        if (file == null) {
            return;
        }

        // show image ngay
        Image img = new Image(file.toURI().toString(), true);
        imgAvatar.setImage(img);

        // update DB
        if (dao.updateAvatar(emp.getEmployeeId(), file.getAbsolutePath())) {
            // update session
            emp.setImagePath(file.getAbsolutePath());
        }
    }

    // ================== CHANGE PASSWORD ==================
    @FXML
    private void handleOpenChangePassword() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/profile_update.fxml")
            );
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Change Password");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
