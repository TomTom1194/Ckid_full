package com.ckid;

import dao.EmployeeDAO;
import model.Employees;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.scene.Node;

public class EmployeesController implements Initializable {

    @FXML private TableView<Employees> employeesTable;

    @FXML private TableColumn<Employees, String> idColumn;
    @FXML private TableColumn<Employees, String> nameColumn;
    @FXML private TableColumn<Employees, String> imageColumn;
    @FXML private TableColumn<Employees, String> roleColumn;
    @FXML private TableColumn<Employees, String> phoneColumn;
    @FXML private TableColumn<Employees, String> emailColumn;
    @FXML private TableColumn<Employees, LocalDate> hireDateColumn;
    @FXML private TableColumn<Employees, BigDecimal> salaryColumn;
    @FXML private TableColumn<Employees, String> statusColumn;
    @FXML private TableColumn<Employees, String> userColumn;
    @FXML private TableColumn<Employees, String> passwordColumn;

    @FXML private TextField nameSearchField;
    @FXML private Button showAllButton;
    @FXML private Button addButton;
    

    private final EmployeeDAO dao = new EmployeeDAO();

    // ================= INIT =================
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        idColumn.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        imageColumn.setCellValueFactory(new PropertyValueFactory<>("imagePath")); // 🔥 THIẾU DÒNG NÀY
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        hireDateColumn.setCellValueFactory(new PropertyValueFactory<>("hireDate"));
        salaryColumn.setCellValueFactory(new PropertyValueFactory<>("salary"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        userColumn.setCellValueFactory(new PropertyValueFactory<>("user"));
        passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));

        

        loadData();
        showAllButton.setDisable(true);
    }

    private void loadData() {
        ObservableList<Employees> list =
                FXCollections.observableArrayList(dao.getAllEmployees());
        employeesTable.setItems(list);
    }

    // ================= SEARCH =================
    @FXML
    private void searchByName(ActionEvent e) {
        String name = nameSearchField.getText().trim();
        if (name.isEmpty()) {
            alert("Warning", "Please enter name to search", Alert.AlertType.WARNING);
            return;
        }
        employeesTable.setItems(
            FXCollections.observableArrayList(
                dao.searchEmployeeByName(name)
            )
        );
        showAllButton.setDisable(false);
    }

    @FXML
    private void showAllEmployees(ActionEvent event) {
        loadData();
        nameSearchField.clear();
        showAllButton.setDisable(true);
    }

    // ================= ADD =================
    @FXML
    private void OpenAddEmployee(ActionEvent e) {
        openForm("/view/employee_add.fxml", "Add Employee");
    }

    // ================= VIEW =================
    @FXML
    private void OpenViewEmployee(ActionEvent e) {
        Employees emp = employeesTable.getSelectionModel().getSelectedItem();
        if (emp == null) {
            alert("Error", "Please select an employee", Alert.AlertType.WARNING);
            return;
        }
        openDetail(emp, false);
    }

    // ================= UPDATE =================
    @FXML
    private void OpenUpdateEmployee(ActionEvent e) {
        Employees emp = employeesTable.getSelectionModel().getSelectedItem();
        if (emp == null) {
            alert("Error", "Please select an employee", Alert.AlertType.WARNING);
            return;
        }
        openDetail(emp, true);
    }

    // ================= DELETE =================
    @FXML
    private void DeleteEmployee(ActionEvent e) {
        Employees emp = employeesTable.getSelectionModel().getSelectedItem();
        if (emp == null) {
            alert("Error", "Please select an employee", Alert.AlertType.WARNING);
            return;
        }
        if (dao.softDeleteEmployee(emp.getEmployeeId())) {
            loadData();
        }
    }

    // ================= HELPER =================
    private void openDetail(Employees emp, boolean isUpdate) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/employee_detail.fxml")
            );
            Parent root = loader.load();
            EmployeesDetailController ctrl = loader.getController();
            ctrl.setEmployee(emp, isUpdate);
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.showAndWait();
            loadData();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openForm(String fxml, String title) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxml));
            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.showAndWait();
            loadData();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void alert(String t, String c, Alert.AlertType type) {
        Alert a = new Alert(type, c);
        a.setHeaderText(null);
        a.setTitle(t);
        a.show();
    }

    
}
