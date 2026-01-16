package com.ckid;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.Employees_Working_Time;

public class EmployeesWorkingTimeViewController {

    // ===== FIELDS (TRÙNG fx:id TRONG FXML) =====
    @FXML private Label idField;
    @FXML private Label employeeIdField;
    @FXML private Label nameField;
    @FXML private Label dateField;
    @FXML private Label checkInTimeField;
    @FXML private Label checkOutTimeField;
    @FXML private Label totalHoursField;

    /**
     * Nhận dữ liệu từ bảng Employees_Working_Time
     */
    public void setData(Employees_Working_Time wt) {
        if (wt == null) return;

        idField.setText(String.valueOf(wt.getId()));
        employeeIdField.setText(wt.getEmployeeId());

        // 🔥 SỬA Ở ĐÂY
        nameField.setText(wt.getFullName()); // kế thừa từ Employees

        dateField.setText(
                wt.getWorkDate() != null
                        ? wt.getWorkDate().toString()
                        : ""
        );

        checkInTimeField.setText(
                wt.getCheckIn() != null
                        ? wt.getCheckIn().toString()
                        : ""
        );

        checkOutTimeField.setText(
                wt.getCheckOut() != null
                        ? wt.getCheckOut().toString()
                        : ""
        );

        totalHoursField.setText(String.valueOf(wt.getTotalHours()));
    }

    // ===== CLOSE BUTTON =====
    @FXML
    private void handleClose(ActionEvent e) {
        Stage stage = (Stage) ((Node) e.getSource())
                .getScene()
                .getWindow();
        stage.close();
    }
}
