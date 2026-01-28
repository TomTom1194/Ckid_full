package com.ckid;

import dao.EmployeeDAO;
import java.sql.SQLException;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Employees_Working_Time;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.LocalTime;
import javafx.beans.property.SimpleStringProperty;

public class EmployeesWorkingTimeController {

//    private boolean isLoggedIn = false;
//    private LocalTime checkInTime;
    private final EmployeeDAO dao = new EmployeeDAO();

    // ===== TABLE =====
    @FXML
    private TableView<Employees_Working_Time> workingTimeTable;
    @FXML
    private TableColumn<Employees_Working_Time, Integer> idColumn;
    @FXML
    private TableColumn<Employees_Working_Time, String> employeeIdColumn;
    @FXML
    private TableColumn<Employees_Working_Time, String> nameColumn;
    @FXML
    private TableColumn<Employees_Working_Time, String> dateColumn;

    @FXML
    private TableColumn<Employees_Working_Time, LocalTime> checkInColumn;
    @FXML
    private TableColumn<Employees_Working_Time, LocalTime> checkOutColumn;
    @FXML
    private TableColumn<Employees_Working_Time, Float> totalHoursColumn;

    @FXML
    private TextField nameField;

//    private void switchScene(String fxml, ActionEvent e) {
//        try {
//            Parent root = FXMLLoader.load(getClass().getResource(fxml));
//            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
//            stage.setScene(new Scene(root));
//            stage.show();
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//    }
    @FXML
    public void initialize() {

        DateTimeFormatter dateFmt
                = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        dateColumn.setCellValueFactory(d -> {
            LocalDateTime dt = d.getValue().getWorkDateTime(); // ✅ ĐÚNG
            return new SimpleStringProperty(
                    dt != null ? dt.toLocalDate().format(dateFmt) : ""
            );
        });

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        employeeIdColumn.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        nameColumn.setCellValueFactory(
                d -> new SimpleStringProperty(d.getValue().getFullName())
        );
        checkInColumn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        checkOutColumn.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        totalHoursColumn.setCellValueFactory(new PropertyValueFactory<>("totalHours"));

        loadTable();
    }

    // ===== LOGIN / LOGOUT =====
//    @FXML
//    private void login_logout(ActionEvent e) {
//        try {
//            if (!isLoggedIn) {
//
//                FXMLLoader loader = new FXMLLoader(
//                        getClass().getResource("/view/employee_working_time_login_logout.fxml")
//                );
//                Stage stage = new Stage();
//                stage.setScene(new Scene(loader.load()));
//                stage.showAndWait();
//
//                if (EmployeesLoginLogoutController.loggedEmployee != null) {
//
//                    
//                    if (dao.isEmployeeWorking(
//                            EmployeesLoginLogoutController.loggedEmployee.getEmployeeId())) {
//
//                        new Alert(Alert.AlertType.WARNING,
//                                "Employee is already checked in!").show();
//                        return;
//                    }
//
//                    // ✅ CHECK-IN
//                    isLoggedIn = true;
//                    checkInTime = LocalTime.now();
//
//                    dao.insertCheckIn(
//                            EmployeesLoginLogoutController.loggedEmployee.getEmployeeId(),
//                            EmployeesLoginLogoutController.loggedEmployee.getFullName(),
//                            LocalDate.now(),
//                            checkInTime
//                    );
//
//                    loadTable();
//                }
//
//            } else {
//                // ✅ LOGOUT
//                LocalTime checkOutTime = LocalTime.now();
//
//                dao.updateCheckOut(
//                        EmployeesLoginLogoutController.loggedEmployee.getEmployeeId(),
//                        checkOutTime
//                );
//
//                isLoggedIn = false;
//                EmployeesLoginLogoutController.loggedEmployee = null;
//                loadTable();
//            }
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//    }
    private void loadTable() {
        workingTimeTable.getItems().setAll(dao.getAllWorkingTime());
    }

    @FXML
    private void searchByName(ActionEvent e) {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING,
                    "Please enter name to search").show();
            return;
        }

        workingTimeTable.getItems()
                .setAll(dao.searchWorkingTimeByName(name));
    }

    @FXML
    private void showAll(ActionEvent e) {
        loadTable();
    }

    @FXML
    private void update(ActionEvent e) {
        Employees_Working_Time selected
                = workingTimeTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(Alert.AlertType.WARNING,
                    "Please select a record").show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/employee_working_time_update.fxml")
            );
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));

            EmployeesWorkingTimeUpdateController controller
                    = loader.getController();
            controller.setData(selected);

            stage.showAndWait();
            loadTable();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    private void handleUpdate(ActionEvent e) throws SQLException {
        Employees_Working_Time selected
                = workingTimeTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(Alert.AlertType.WARNING,
                    "Please select a record").show();
            return;
        }

        LocalTime checkIn = selected.getCheckIn();
        LocalTime checkOut = selected.getCheckOut();

        if (checkIn == null || checkOut == null) {
            new Alert(Alert.AlertType.ERROR,
                    "Check-in and Check-out time must not be empty!")
                    .show();
            return;
        }

        if (checkOut.isBefore(checkIn)) {
            new Alert(Alert.AlertType.ERROR,
                    "Check-out time cannot be earlier than check-in time!")
                    .show();
            return; // ⛔ CHẶN UPDATE
        }

        // ✅ HỢP LỆ → UPDATE
        boolean ok = dao.updateCheckInOut(
                selected.getId(),
                checkIn,
                checkOut
        );

        if (!ok) {
            new Alert(Alert.AlertType.ERROR,
                    "Update failed!").show();
        }

        loadTable();
    }

    @FXML
    private void view(ActionEvent e) {
        Employees_Working_Time selected
                = workingTimeTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            new Alert(Alert.AlertType.WARNING,
                    "Please select a record").show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/employee_working_time_view.fxml")
            );
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));

            EmployeesWorkingTimeViewController controller
                    = loader.getController();
            controller.setData(selected);

            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}
