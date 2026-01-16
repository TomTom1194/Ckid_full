package com.ckid;

import dao.EmployeeDAO;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Employees;
import model.Salary;
import javafx.util.Callback;
import java.time.format.DateTimeFormatter;

public class SalaryController implements Initializable {

    @FXML
    private DatePicker monthPicker;
    @FXML
    private TableView<Salary> payrollTable;
    @FXML
    private TableColumn<Salary, Integer> idColumn;
    @FXML
    private TableColumn<Salary, String> employeeIdColumn;
    @FXML
    private TableColumn<Salary, LocalDate> monthYearColumn;

    @FXML
    private TableColumn<Salary, BigDecimal> baseSalaryColumn;
    @FXML
    private TableColumn<Salary, Float> totalHoursColumn;
    @FXML
    private TableColumn<Salary, Float> overtimeColumn;
    @FXML
    private TableColumn<Salary, BigDecimal> bonusColumn;
    @FXML
    private TableColumn<Salary, BigDecimal> deductionsColumn;
    @FXML
    private TableColumn<Salary, BigDecimal> finalSalaryColumn;
    @FXML
    private TableColumn<Salary, LocalDateTime> generatedDateColumn;

    private final EmployeeDAO dao = new EmployeeDAO();
    private final ObservableList<Salary> list = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        employeeIdColumn.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        baseSalaryColumn.setCellValueFactory(new PropertyValueFactory<>("baseSalary"));
        totalHoursColumn.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        overtimeColumn.setCellValueFactory(new PropertyValueFactory<>("overtime"));
        bonusColumn.setCellValueFactory(new PropertyValueFactory<>("bonus"));
        deductionsColumn.setCellValueFactory(new PropertyValueFactory<>("deductions"));
        finalSalaryColumn.setCellValueFactory(new PropertyValueFactory<>("finalSalary"));

        monthYearColumn.setCellValueFactory(
                new PropertyValueFactory<>("monthYear"));

        monthYearColumn.setCellFactory(column -> new TableCell<Salary, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText(item.toString().substring(0, 7)); // yyyy-MM
                }
            }
        });

        // ===== GENERATED DATE FORMAT =====
        DateTimeFormatter formatter
                = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        generatedDateColumn.setCellValueFactory(
                new PropertyValueFactory<>("generatedDate")
        );
        generatedDateColumn.setCellFactory(column -> new TableCell<Salary, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(formatter));
            }
        });

        payrollTable.setItems(list);

        loadAll();
    }

    private void loadAll() {
        list.clear();
        String monthYear = LocalDate.now().toString().substring(0, 7);
        buildSalary(monthYear);
    }

    private void buildSalary(String monthYearStr) {
        List<Employees> employees = dao.getAllEmployees();
        list.clear();

        LocalDate monthYear = LocalDate.parse(monthYearStr + "-01");

        int index = 1;
        for (Employees e : employees) {

            float totalHours
                    = dao.getTotalHoursByEmployeeAndMonth(
                            e.getEmployeeId(), monthYearStr
                    );

            BigDecimal hourlyRate
                    = e.getSalary() != null ? e.getSalary() : BigDecimal.ZERO;

            float overtimeHours = totalHours > 200 ? totalHours - 200 : 0;

            BigDecimal normalPay
                    = BigDecimal.valueOf(Math.min(totalHours, 200))
                            .multiply(hourlyRate);

            BigDecimal otPay
                    = BigDecimal.valueOf(overtimeHours)
                            .multiply(hourlyRate)
                            .multiply(BigDecimal.valueOf(1.5));

            BigDecimal finalSalary = normalPay.add(otPay);

            Salary s = new Salary();
            s.setId(index++);
            s.setEmployeeId(e.getEmployeeId());
            s.setMonthYear(monthYear);
            s.setBaseSalary(hourlyRate);
            s.setTotalHours(totalHours);
            s.setOvertime(overtimeHours);
            s.setBonus(BigDecimal.ZERO);
            s.setDeductions(BigDecimal.ZERO);
            s.setFinalSalary(finalSalary);
            s.setGeneratedDate(LocalDateTime.now());

            list.add(s);
        }
    }

    @FXML
    private void searchByMonth(ActionEvent e) {
        if (monthPicker.getValue() == null) {
            return;
        }
        list.clear();
        String monthYear = monthPicker.getValue().toString().substring(0, 7);
        buildSalary(monthYear);
    }

    @FXML
    private void showAll(ActionEvent e) {
        loadAll();
    }

    // NAV
}

//    @FXML
//    private void chotLuong(ActionEvent e) {
//        for (Salary s : list) {
//            dao.insertSalary(s);
//        }
//        new Alert(Alert.AlertType.INFORMATION,
//                "Đã chốt lương thành công").show();
//    }
//    @FXML
//    private void applyDeduction(ActionEvent event) {
//    }

