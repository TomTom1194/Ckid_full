package com.ckid;

import dao.EmployeeDAO;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Employees;
import model.Salary;

import java.time.format.DateTimeFormatter;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class SalaryController implements Initializable {

    // ===== UI =====
    @FXML
    private TableView<Salary> payrollTable;

    @FXML
    private TableColumn<Salary, Integer> idColumn;
    @FXML
    private TableColumn<Salary, String> employeeIdColumn;
    @FXML
    private TableColumn<Salary, String> colName;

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

    @FXML
    private TextField tfName;
    @FXML
    private ComboBox<Integer> cbMonth;
    @FXML
    private ComboBox<Integer> cbYear;

    // ===== DATA =====
    private final EmployeeDAO dao = new EmployeeDAO();

    // master list: full data (nhiều tháng)
    private final ObservableList<Salary> masterList = FXCollections.observableArrayList();

    // view list: filtered data
    private final ObservableList<Salary> viewList = FXCollections.observableArrayList();
    @FXML
    private Button btnDetail;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // ===== Combo month/year (chỉ filter) =====
        cbMonth.getItems().setAll(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12);

        int nowYear = LocalDate.now().getYear();
        for (int y = nowYear - 5; y <= nowYear + 5; y++) {
            cbYear.getItems().add(y);
        }

        // bạn có thể để null = không filter tháng/năm
        cbMonth.setValue(LocalDate.now().getMonthValue());
        cbYear.setValue(nowYear);

        // hiển thị 01..12
        cbMonth.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : String.format("%02d", item));
            }
        });
        cbMonth.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : String.format("%02d", item));
            }
        });

        // ===== Table columns =====
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        employeeIdColumn.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));

        baseSalaryColumn.setCellValueFactory(new PropertyValueFactory<>("baseSalary"));
        totalHoursColumn.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        overtimeColumn.setCellValueFactory(new PropertyValueFactory<>("overtime"));
        bonusColumn.setCellValueFactory(new PropertyValueFactory<>("bonus"));
        deductionsColumn.setCellValueFactory(new PropertyValueFactory<>("deductions"));
        finalSalaryColumn.setCellValueFactory(new PropertyValueFactory<>("finalSalary"));

        monthYearColumn.setCellValueFactory(new PropertyValueFactory<>("monthYear"));
        monthYearColumn.setCellFactory(column -> new TableCell<Salary, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.toString().substring(0, 7)); // yyyy-MM
            }
        });

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        generatedDateColumn.setCellValueFactory(new PropertyValueFactory<>("generatedDate"));
        generatedDateColumn.setCellFactory(column -> new TableCell<Salary, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.format(dtf));
            }
        });

        payrollTable.setItems(viewList);

        // ===== Build master data (multi-month) =====
        reloadFromWorkingTime();   // build + auto upsert monthly_salary

        // ===== listeners: chỉ filter =====
        cbMonth.valueProperty().addListener((obs, o, n) -> applyFilters());
        cbYear.valueProperty().addListener((obs, o, n) -> applyFilters());
        tfName.textProperty().addListener((obs, o, n) -> applyFilters());
    }

    private void reloadFromWorkingTime() {
        masterList.clear();

        List<Employees> employees = dao.getAllEmployees();
        Map<String, Employees> empMap = new HashMap<>();
        for (Employees e : employees) {
            empMap.put(e.getEmployeeId(), e);
        }

        
        Map<String, Salary> adjMap = dao.getMonthlyAdjustmentsMap();

        
        List<EmployeeDAO.SalaryAggRow> agg = dao.getMonthlyHoursAgg();

        LocalDateTime now = LocalDateTime.now();

        int index = 1;
        for (EmployeeDAO.SalaryAggRow r : agg) {
            Employees e = empMap.get(r.employeeId);
            if (e == null || r.monthYear == null) {
                continue;
            }

            float totalHours = r.totalHours;

            BigDecimal hourlyRate = e.getSalary() != null ? e.getSalary() : BigDecimal.ZERO;
            float overtimeHours = totalHours > 200 ? totalHours - 200 : 0;

            BigDecimal normalPay = BigDecimal.valueOf(Math.min(totalHours, 200)).multiply(hourlyRate);
            BigDecimal otPay = BigDecimal.valueOf(overtimeHours)
                    .multiply(hourlyRate)
                    .multiply(BigDecimal.valueOf(1.5));

            
            String key = r.employeeId + "|" + r.monthYear.toString().substring(0, 7); // empId|yyyy-MM
            Salary adj = adjMap.get(key);

            BigDecimal bonus = (adj == null || adj.getBonus() == null) ? BigDecimal.ZERO : adj.getBonus();
            BigDecimal deductions = (adj == null || adj.getDeductions() == null) ? BigDecimal.ZERO : adj.getDeductions();

            BigDecimal finalSalary = normalPay.add(otPay).add(bonus).subtract(deductions);
            if (finalSalary.signum() < 0) {
                finalSalary = BigDecimal.ZERO;
            }

            Salary s = new Salary();
            s.setId(index++);
            s.setEmployeeId(r.employeeId);
            s.setFullName(e.getFullName());
            s.setMonthYear(r.monthYear);     // yyyy-MM-01

            s.setBaseSalary(hourlyRate);
            s.setTotalHours(totalHours);
            s.setOvertime(overtimeHours);

            // ✅ không set 0 nữa
            s.setBonus(bonus);
            s.setDeductions(deductions);
            s.setFinalSalary(finalSalary);

            // generated_date: nếu DB đã có thì giữ lại cho đúng lịch sử, còn không thì now
            if (adj != null && adj.getGeneratedDate() != null) {
                s.setGeneratedDate(adj.getGeneratedDate());
            } else {
                s.setGeneratedDate(now);
            }

            // ✅ upsert nhưng KHÔNG được reset bonus/deductions
            dao.insertOrUpdateSalaryKeepAdjustments(s);

            masterList.add(s);
        }

        applyFilters();
    }

    /**
     * filter masterList => viewList theo month/year và name keyword
     */
    private void applyFilters() {
        viewList.setAll(masterList);

        // filter theo combobox month/year (nếu chọn)
        Integer m = cbMonth.getValue();
        Integer y = cbYear.getValue();

        if (m != null && y != null) {
            viewList.removeIf(s -> {
                if (s.getMonthYear() == null) {
                    return true;
                }
                return s.getMonthYear().getYear() != y || s.getMonthYear().getMonthValue() != m;
            });
        }

        // filter theo name
        String kw = tfName.getText() == null ? "" : tfName.getText().trim().toLowerCase();
        if (!kw.isEmpty()) {
            viewList.removeIf(s -> s.getFullName() == null || !s.getFullName().toLowerCase().contains(kw));
        }
    }

    @FXML
    private void ViewDetail(ActionEvent event) {
        Salary selected = payrollTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Please select a row first!").show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/employee_salary_detail.fxml")
            );
            Parent root = loader.load();

            EmployeeSalaryDetailController c = loader.getController();
            c.setSalary(selected);

            Stage stage = new Stage();
            stage.setTitle("Salary Detail");
            stage.setScene(new Scene(root));
            stage.initOwner(payrollTable.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setResizable(false);

            stage.showAndWait(); // ✅ chờ đóng detail

            // ✅ reload lại để lấy bonus/deductions mới từ DB
            reloadFromWorkingTime();

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Cannot open salary detail screen!").show();
        }
    }

}

//     private void chotLuong() {
//        for (Salary s : list) {
//            dao.insertSalary(s);
//        }
//        new Alert(Alert.AlertType.INFORMATION,
//                "Đã chốt lương thành công").show();
//    }
//    @FXML
//    private void applyDeduction(ActionEvent event) {
//    }

