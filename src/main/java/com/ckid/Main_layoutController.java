/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import dao.EmployeeDAO;
import model.Employees;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * FXML Controller class
 *
 * @author fullhouse
 */
public class Main_layoutController implements Initializable {

    @FXML
    private Button btnOrders;
    @FXML
    private Button btnMenu;
    @FXML
    private Button btnEmployees;
    @FXML
    private Button btnIngredients;
//    @FXML
//    private Button btnSalary;
    @FXML
    private Button btnCustomers;
    @FXML
    private Button btnVouchers;
//    private Button btnCalculating;
    @FXML
    private StackPane contentPane;
    @FXML
    private Label username;
    @FXML
    private Button btnProfile;
    //logout
    // logout
    @FXML
    private Button btnLogout;
    @FXML
    private Button btnDashboard;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
//        System.out.println("btnOrders=" + btnOrders);
//        System.out.println("btnMenu=" + btnMenu);
//        System.out.println("btnEmployees=" + btnEmployees);
//        System.out.println("btnIngredients=" + btnIngredients);
//        System.out.println("btnCustomers=" + btnCustomers);
//        System.out.println("btnVouchers=" + btnVouchers);
//        System.out.println("btnCalculating=" + btnCalculating);
//        System.out.println("contentPane=" + contentPane);
//        System.out.println("username=" + username);

//        setUsername("Admin");
        setMenuDisable(true);

        Platform.runLater(() -> {
            showLoginDialog();
            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.setOnCloseRequest(this::handleCloseApp);
        });
    }

    public void setUsername(String name) {
        username.setText(name);
    }

    @FXML
    private void openOrders() {
        loadView("orders.fxml", btnOrders);
    }

    @FXML
    private void openMenu() {
        loadView("menu.fxml", btnMenu);
    }

    @FXML
    private void openEmployees() {
        loadView("employee_root.fxml", btnEmployees);
    }

    @FXML
    private void openIngredients() {
        loadView("ingredients.fxml", btnIngredients);
    }

    @FXML
    private void openProfile() {
        loadView("profile.fxml", btnProfile);
    }

    @FXML
    private void openCustomers() {
        loadView("customers.fxml", btnCustomers);
    }

    @FXML
    private void openVouchers() {
        loadView("vouchers.fxml", btnVouchers);
    }

    @FXML
    private void openDashboard() {
        loadView("dashboard.fxml", btnDashboard);
    }

    private void loadView(String fxml, Button activeBtn) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/" + fxml)
            );
            Parent view = loader.load();
            contentPane.getChildren().setAll(view);
            setActiveButton(activeBtn);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveButton(Button activeBtn) {
        Button[] buttons = {
            btnDashboard,
            btnOrders, btnMenu, btnEmployees, btnIngredients,
            btnCustomers, btnVouchers, btnProfile
        };

        for (Button btn : buttons) {
            btn.getStyleClass().remove("active");
        }

        activeBtn.getStyleClass().add("active");
    }
    // ===== LOGIN + LOGOUT =====

    private final EmployeeDAO dao = new EmployeeDAO();
    private LocalTime checkInTime;
    //LOGIN + CHECK IN

    private void showLoginDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/employee_working_time_login_logout.fxml")
            );
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(contentPane.getScene().getWindow());
            stage.showAndWait();

            Employees emp = SessionController.get();
            if (emp == null) {
                System.exit(0);
            }

            if (dao.isEmployeeWorking(emp.getEmployeeId())) {
                new Alert(
                        Alert.AlertType.ERROR,
                        "You must logout before login again!"
                ).showAndWait();
                SessionController.clear();
                showLoginDialog();
                return;
            }

            // ✅ CHECK-IN
            dao.insertCheckIn(
                    emp.getEmployeeId(),
                    LocalDateTime.now(),
                    LocalTime.now()
            );

            setUsername(emp.getFullName());
            setMenuDisable(false);
            applyRolePermissions(emp);

            openHomeByRole(emp); 

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //LOGOUT
    @FXML
    private void handleCheckOut(ActionEvent e) {

        Employees emp = SessionController.get();
        if (emp == null) {
            return;
        }

        dao.updateCheckOut(emp.getEmployeeId(), LocalTime.now());

        SessionController.clear();

        setMenuDisable(true);

        showLoginDialog();
    }

    private void setMenuDisable(boolean disable) {
        if (btnOrders != null) {
            btnOrders.setDisable(disable);
        }
        if (btnMenu != null) {
            btnMenu.setDisable(disable);
        }
        if (btnEmployees != null) {
            btnEmployees.setDisable(disable);
        }
        if (btnIngredients != null) {
            btnIngredients.setDisable(disable);
        }
        if (btnCustomers != null) {
            btnCustomers.setDisable(disable);
        }
        if (btnVouchers != null) {
            btnVouchers.setDisable(disable);
        }
        if (btnDashboard != null) {
            btnDashboard.setDisable(disable);
        }
        if (btnProfile != null) {
            btnProfile.setDisable(disable);
        }
        if (btnLogout != null) {
            btnLogout.setDisable(disable);
        }
    }

    private void handleCloseApp(WindowEvent event) {
        Employees emp = SessionController.get();

        if (emp == null) {
            return;
        }

        if (dao.isEmployeeWorking(emp.getEmployeeId())) {

            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Warning");
            alert.setHeaderText("You have not checked out!");
            alert.setContentText("Please CHECK OUT before exiting the application.");

            alert.showAndWait();

            event.consume();
        }
    }

    private void applyRolePermissions(Employees emp) {
        if (emp == null) {
            return;
        }

        String role = emp.getRole();
        if (role == null) {
            role = "";
        }
        role = role.trim().toUpperCase();

        btnDashboard.setVisible(false);
        btnOrders.setVisible(false);
        btnMenu.setVisible(false);
        btnEmployees.setVisible(false);
        btnIngredients.setVisible(false);
        btnCustomers.setVisible(false);
        btnVouchers.setVisible(false);
        btnProfile.setVisible(false);

        btnDashboard.setManaged(false);
        btnOrders.setManaged(false);
        btnMenu.setManaged(false);
        btnEmployees.setManaged(false);
        btnIngredients.setManaged(false);
        btnCustomers.setManaged(false);
        btnVouchers.setManaged(false);
        btnProfile.setManaged(false);

        // ===== LEADER =====
        if ("LEADER".equals(role)) {

            showButton(btnProfile);
            showButton(btnOrders);
            showButton(btnMenu);
            showButton(btnIngredients);
            showButton(btnCustomers);

            return;
        }

        // ===== ADMIN ===== 
        if ("ADMIN".equals(role)) {
            showButton(btnDashboard);
            showButton(btnOrders);
            showButton(btnMenu);
            showButton(btnEmployees);
            showButton(btnIngredients);
            showButton(btnCustomers);
            showButton(btnVouchers);
            showButton(btnProfile);
            return;
        }

        // ===== STAFF ===== 
        if ("STAFF".equals(role)) {
            showButton(btnOrders);
            showButton(btnMenu);

            showButton(btnCustomers);
            showButton(btnProfile);
            return;
        }
    }

    private void showButton(Button b) {
        if (b == null) {
            return;
        }
        b.setVisible(true);
        b.setManaged(true);
    }

    private void openHomeByRole(Employees emp) {
        if (emp == null) {
            return;
        }

        String role = emp.getRole();
        role = (role == null) ? "" : role.trim().toUpperCase();

        if ("ADMIN".equals(role)) {
            openDashboard();   // admin vào Dashboard
        } else {
            openProfile();     // LEADER/STAFF vào Profile
        }
    }

}
