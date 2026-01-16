package com.ckid;

import dao.EmployeeDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Employees_Working_Time;
import java.time.LocalTime;

public class EmployeesWorkingTimeUpdateController {

    @FXML private TextField checkInField;
    @FXML private TextField checkOutField;
    @FXML private Label nameLabel;
    @FXML private Label errorLabel;

    private Employees_Working_Time data;
    private final EmployeeDAO dao = new EmployeeDAO();

    public void setData(Employees_Working_Time wt) {
        this.data = wt;
        nameLabel.setText(wt.getFullName());
        checkInField.setText(wt.getCheckIn() != null ? wt.getCheckIn().toString() : "");
        checkOutField.setText(wt.getCheckOut() != null ? wt.getCheckOut().toString() : "");
    }

    @FXML
    private void handleUpdate(ActionEvent e) {
        try {
            LocalTime checkIn = LocalTime.parse(checkInField.getText());
            LocalTime checkOut = LocalTime.parse(checkOutField.getText());

            if (checkOut.isBefore(checkIn)) {
                errorLabel.setText("Check-out cannot be earlier than check-in");
                return;
            }

            dao.updateCheckInOut(data.getId(), checkIn, checkOut);
            ((Stage) checkInField.getScene().getWindow()).close();

        } catch (Exception ex) {
            errorLabel.setText("Invalid time format (HH:mm)");
        }
    }

    @FXML
    private void handleClose(ActionEvent e) {
        ((Stage) checkInField.getScene().getWindow()).close();
    }
}
