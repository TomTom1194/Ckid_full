package com.ckid;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.ResourceBundle;

public class EmployeeRootController implements Initializable {

    @FXML private StackPane contentStack;

    @FXML private Button employeeBtn;
    @FXML private Button workingTimeBtn;
    @FXML private Button payrollBtn;

    private Parent employeePage;
    private Parent workingTimePage;
    private Parent payrollPage;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        employeePage = load("/view/employees.fxml");                
        workingTimePage = load("/view/employee_working_time.fxml"); 
        payrollPage = load("/view/employee_salary.fxml");           

        contentStack.getChildren().addAll(employeePage, workingTimePage, payrollPage);

        showPage(employeePage);
        setActive(employeeBtn);
    }

    private Parent load(String fxml) {
        try {
            return FXMLLoader.load(getClass().getResource(fxml));
        } catch (Exception e) {
            throw new RuntimeException("Cannot load FXML: " + fxml, e);
        }
    }

    private void showPage(Parent page) {
        for (var n : contentStack.getChildren()) {
            n.setVisible(false);
            n.setManaged(false);
        }
        page.setVisible(true);
        page.setManaged(true);
        page.toFront();
    }

    private void setActive(Button active) {
        employeeBtn.setDisable(false);
        workingTimeBtn.setDisable(false);
        payrollBtn.setDisable(false);

        active.setDisable(true);
    }

    @FXML
    private void goEmployee() {
        showPage(employeePage);
        setActive(employeeBtn);
    }

    @FXML
    private void goWorkingTime() {
        showPage(workingTimePage);
        setActive(workingTimeBtn);
    }

    @FXML
    private void goPayroll() {
        showPage(payrollPage);
        setActive(payrollBtn);
    }
}
