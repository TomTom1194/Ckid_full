package com.ckid;

import dao.EmployeeDAO;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.Salary;

public class EmployeeSalaryDetailController implements Initializable {

    @FXML private Label lblId;
    @FXML private Button btnCancel;
    @FXML private Button btnEdit;

    @FXML private TextField txtEmployeeId;
    @FXML private TextField tfname;

    @FXML private TextField txtMonthYear;
    @FXML private TextField txtGeneratedDate;

    @FXML private TextField txtBaseSalary;
    @FXML private TextField txtTotalHoursWorked;
    @FXML private TextField txtOvertimeHours;
    @FXML private TextField txtBonus;
    @FXML private TextField txtDeductions;
    @FXML private TextField txtFinalSalary;

    @FXML private Label lblHint;

    private Salary salary;
    private boolean editMode = false;

    private final EmployeeDAO dao = new EmployeeDAO();

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // mặc định chỉ xem
        setEditable(false);
        lblHint.setText("View only");
    }

    // ===== method nhận dữ liệu từ SalaryController =====
    public void setSalary(Salary s) {
        this.salary = s;

        if (s == null) return;

        lblId.setText(String.valueOf(s.getId()));

        txtEmployeeId.setText(nvl(s.getEmployeeId()));
        tfname.setText(nvl(s.getFullName()));

        // yyyy-MM
        txtMonthYear.setText(s.getMonthYear() == null ? "" : s.getMonthYear().toString().substring(0, 7));

        // generated date
        txtGeneratedDate.setText(
                s.getGeneratedDate() == null ? "" : s.getGeneratedDate().format(dtf)
        );

        txtBaseSalary.setText(formatMoney(s.getBaseSalary()));
        txtTotalHoursWorked.setText(formatFloat(s.getTotalHours()));
        txtOvertimeHours.setText(formatFloat(s.getOvertime()));

        txtBonus.setText(formatMoney(s.getBonus()));
        txtDeductions.setText(formatMoney(s.getDeductions()));
        txtFinalSalary.setText(formatMoney(s.getFinalSalary()));

        recalcFinalSalaryPreview();
    }

    // ===== Button Cancel =====
    @FXML
    private void onCancel(ActionEvent event) {
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

    // ===== Button Edit / Save =====
    @FXML
    private void onEdit(ActionEvent event) {
        if (salary == null) {
            new Alert(Alert.AlertType.WARNING, "Salary data is null!").show();
            return;
        }

        // chuyển chế độ
        if (!editMode) {
            // bật edit
            editMode = true;
            btnEdit.setText("SAVE");
            lblHint.setText("Edit mode: only Bonus & Deductions");
            setEditable(true);
            return;
        }

        // đang edit -> SAVE
        try {
            BigDecimal bonus = parseMoney(txtBonus.getText());
            BigDecimal deductions = parseMoney(txtDeductions.getText());

            if (bonus.signum() < 0 || deductions.signum() < 0) {
                new Alert(Alert.AlertType.WARNING, "Bonus/Deductions must be >= 0").show();
                return;
            }

            // update lại object local
            salary.setBonus(bonus);
            salary.setDeductions(deductions);

            // tính lại final salary (base + OT + bonus - deductions)
            BigDecimal base = salary.getBaseSalary() == null ? BigDecimal.ZERO : salary.getBaseSalary();
            BigDecimal finalSal = computeFinalSalary(base, salary.getTotalHours(), salary.getOvertime(), bonus, deductions);
            salary.setFinalSalary(finalSal);

            // update UI preview
            txtFinalSalary.setText(formatMoney(finalSal));

            // ===== lưu DB =====
            // monthYear trong DB thường lưu dạng DATE yyyy-MM-01
            LocalDate month = salary.getMonthYear();
            if (month == null) {
                // nếu monthYear null, parse lại từ txtMonthYear
                month = LocalDate.parse(txtMonthYear.getText().trim() + "-01");
            }

            boolean ok = dao.updateSalaryAdjustment(
                    salary.getEmployeeId(),
                    month,
                    bonus,
                    deductions,
                    finalSal
            );

            if (!ok) {
                new Alert(Alert.AlertType.ERROR, "Update failed!").show();
                return;
            }

            new Alert(Alert.AlertType.INFORMATION, "Updated successfully!").show();

            // tắt edit
            editMode = false;
            btnEdit.setText("EDIT");
            lblHint.setText("View only");
            setEditable(false);

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Invalid input! Please check Bonus/Deductions.").show();
        }
    }

    // ===== helper: set editable =====
    private void setEditable(boolean editable) {
        // chỉ cho edit 2 field này
        txtBonus.setEditable(editable);
        txtDeductions.setEditable(editable);

        // các field khác luôn read-only
        txtEmployeeId.setEditable(false);
        tfname.setEditable(false);
        txtMonthYear.setEditable(false);
        txtGeneratedDate.setEditable(false);
        txtBaseSalary.setEditable(false);
        txtTotalHoursWorked.setEditable(false);
        txtOvertimeHours.setEditable(false);
        txtFinalSalary.setEditable(false);

        // style hint
        if (editable) {
            txtBonus.setStyle("-fx-background-color: #fff7d6;");
            txtDeductions.setStyle("-fx-background-color: #fff7d6;");
        } else {
            txtBonus.setStyle("");
            txtDeductions.setStyle("");
        }

        // khi user sửa bonus/deductions -> preview final salary luôn
        if (editable) {
            txtBonus.textProperty().addListener((obs, o, n) -> recalcFinalSalaryPreview());
            txtDeductions.textProperty().addListener((obs, o, n) -> recalcFinalSalaryPreview());
        }
    }

    private void recalcFinalSalaryPreview() {
        if (salary == null) return;

        try {
            BigDecimal bonus = parseMoney(txtBonus.getText());
            BigDecimal deductions = parseMoney(txtDeductions.getText());

            BigDecimal base = salary.getBaseSalary() == null ? BigDecimal.ZERO : salary.getBaseSalary();
            BigDecimal finalSal = computeFinalSalary(base, salary.getTotalHours(), salary.getOvertime(), bonus, deductions);
            txtFinalSalary.setText(formatMoney(finalSal));
        } catch (Exception e) {
            // ignore preview error
        }
    }

    private BigDecimal computeFinalSalary(BigDecimal hourlyRate, float totalHours, float overtimeHours,
                                         BigDecimal bonus, BigDecimal deductions) {

        // NOTE: base salary ở đây đang là hourlyRate theo code payroll của bạn
        float normalHours = Math.min(totalHours, 200);

        BigDecimal normalPay = BigDecimal.valueOf(normalHours).multiply(hourlyRate);
        BigDecimal otPay = BigDecimal.valueOf(overtimeHours)
                .multiply(hourlyRate)
                .multiply(BigDecimal.valueOf(1.5));

        BigDecimal total = normalPay.add(otPay)
                .add(bonus == null ? BigDecimal.ZERO : bonus)
                .subtract(deductions == null ? BigDecimal.ZERO : deductions);

        return total.max(BigDecimal.ZERO);
    }

    // ===== parsing/format =====
    private String nvl(String s) {
        return s == null ? "" : s;
    }

    private String formatMoney(BigDecimal v) {
        return v == null ? "0" : v.stripTrailingZeros().toPlainString();
    }

    private String formatFloat(float v) {
        if (Float.isNaN(v)) return "0";
        if (Math.abs(v - (int) v) < 0.00001) return String.valueOf((int) v);
        return String.valueOf(v);
    }

    private BigDecimal parseMoney(String raw) {
        if (raw == null) return BigDecimal.ZERO;
        raw = raw.trim();
        if (raw.isEmpty()) return BigDecimal.ZERO;

        
        raw = raw.replace(",", "").replace(" ", "");
        raw = raw.replace(".", ""); 

        return new BigDecimal(raw);
    }
}
