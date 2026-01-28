package dao;

import com.ckid.ConnectDB;
import java.math.BigDecimal;
import model.Employees;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Employees_Working_Time;
import model.Salary;
//import model.Salary;

public class EmployeeDAO {
    // ===== CHECK ID =====

    public boolean isEmployeeIdExists(String id) {
        String sql = "SELECT 1 FROM employees WHERE employee_id=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== GET ALL (ACTIVE) =====
    public List<Employees> getAllEmployees() {
        List<Employees> list = new ArrayList<>();
        String sql = "SELECT * FROM employees ";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                LocalDate hireDate = rs.getDate("hire_date") != null
                        ? rs.getDate("hire_date").toLocalDate()
                        : null;

                list.add(new Employees(
                        rs.getString("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("image"),
                        rs.getString("role"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        hireDate,
                        rs.getBigDecimal("salary"),
                        rs.getString("status"),
                        rs.getString("user"),
                        rs.getString("password")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===== SEARCH =====
    public List<Employees> searchEmployeeByName(String name) {
        List<Employees> list = new ArrayList<>();
        String sql = "SELECT * FROM employees WHERE status='active' AND full_name LIKE ?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LocalDate hireDate = rs.getDate("hire_date") != null
                        ? rs.getDate("hire_date").toLocalDate()
                        : null;

                list.add(new Employees(
                        rs.getString("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("image"), // ✅
                        rs.getString("role"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        hireDate,
                        rs.getBigDecimal("salary"),
                        rs.getString("status"),
                        rs.getString("user"),
                        rs.getString("password")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===== ADD =====
    public boolean addEmployee(Employees e) {
        String sql
                = "INSERT INTO employees "
                + "(employee_id, full_name, image, role, phone, email, hire_date, salary, status, user, password) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getEmployeeId());
            ps.setString(2, e.getFullName());
            ps.setString(3, e.getImagePath()); // lưu vào cột image
            ps.setString(4, e.getRole());
            ps.setString(5, e.getPhone());
            ps.setString(6, e.getEmail());
            ps.setDate(7, Date.valueOf(e.getHireDate()));
            ps.setBigDecimal(8, e.getSalary());
            ps.setString(9, e.getStatus());
            ps.setString(10, e.getUser());
            ps.setString(11, e.getPassword());
            return ps.executeUpdate() > 0;
        } catch (SQLException e1) {
            e1.printStackTrace();
        }
        return false;
    }

    // ===== UPDATE (ĐỔI ID + ẢNH + ALL) =====
    public boolean updateEmployee(String oldId, Employees e) {
        String sql
                = "UPDATE employees SET employee_id=?, full_name=?, image=?, role=?, phone=?, email=?, "
                + "hire_date=?, salary=?, status=?, user=?, password=? WHERE employee_id=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getEmployeeId());
            ps.setString(2, e.getFullName());
            ps.setString(3, e.getImagePath()); // ✅
            ps.setString(4, e.getRole());
            ps.setString(5, e.getPhone());
            ps.setString(6, e.getEmail());
            ps.setDate(7, Date.valueOf(e.getHireDate()));
            ps.setBigDecimal(8, e.getSalary());
            ps.setString(9, e.getStatus());
            ps.setString(10, e.getUser());
            ps.setString(11, e.getPassword());
            ps.setString(12, oldId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e1) {
            e1.printStackTrace();
        }
        return false;
    }

    // ===== GET IMAGE PATH BY ID =====
    public String getImagePathById(String id) {
        String sql = "SELECT image FROM employees WHERE employee_id=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("image");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== SOFT DELETE =====
    public boolean softDeleteEmployee(String id) {
        String sql = "UPDATE employees SET status='inactive' WHERE employee_id=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ================= WORKING TIME =================
    /**
     * LOGIN -> insert 1 dòng mới
     */
    public List<Employees_Working_Time> getAllWorkingTime() {
        List<Employees_Working_Time> list = new ArrayList<>();
        String sql
                = "SELECT wt.id, wt.employee_id, e.full_name, "
                + "       wt.date, wt.check_in_time, wt.check_out_time, wt.total_hours "
                + "FROM employees_working_time wt "
                + "JOIN employees e ON wt.employee_id = e.employee_id "
                + "ORDER BY wt.date DESC, wt.id DESC";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Employees_Working_Time(
                        rs.getInt("id"),
                        rs.getString("employee_id"),
                        rs.getString("full_name"),
                        // ✅ DATETIME
                        rs.getTimestamp("date").toLocalDateTime(),
                        rs.getTime("check_in_time") != null
                        ? rs.getTime("check_in_time").toLocalTime()
                        : null,
                        rs.getTime("check_out_time") != null
                        ? rs.getTime("check_out_time").toLocalTime()
                        : null,
                        rs.getFloat("total_hours")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Employees_Working_Time> searchWorkingTimeByName(String name) {
        List<Employees_Working_Time> list = new ArrayList<>();
        String sql
                = "SELECT wt.id, wt.employee_id, e.full_name, wt.date, "
                + "       wt.check_in_time, wt.check_out_time, wt.total_hours "
                + "FROM employees_working_time wt "
                + "JOIN employees e ON wt.employee_id = e.employee_id "
                + "WHERE e.full_name LIKE ? "
                + "ORDER BY wt.date DESC, wt.id DESC";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Employees_Working_Time(
                        rs.getInt("id"),
                        rs.getString("employee_id"),
                        rs.getString("full_name"),
                        // ✅ DATETIME
                        rs.getTimestamp("date").toLocalDateTime(),
                        rs.getTime("check_in_time") != null
                        ? rs.getTime("check_in_time").toLocalTime()
                        : null,
                        rs.getTime("check_out_time") != null
                        ? rs.getTime("check_out_time").toLocalTime()
                        : null,
                        rs.getFloat("total_hours")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isEmployeeWorking(String empId) {
        String sql
                = "SELECT COUNT(*) FROM employees_working_time "
                + "WHERE employee_id=? AND check_out_time IS NULL";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ================= CHECK IN / OUT =================
    public boolean insertCheckIn(
            String empId,
            LocalDateTime dateTime,
            LocalTime checkIn
    ) {
        String sql
                = "INSERT INTO employees_working_time (employee_id, date, check_in_time) "
                + "VALUES (?,?,?)";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ps.setTimestamp(2, Timestamp.valueOf(dateTime));
            ps.setTime(3, Time.valueOf(checkIn));
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateCheckOut(String empId, LocalTime checkOut) {
        String sql
                = "UPDATE employees_working_time "
                + "SET check_out_time = ?, "
                + "    total_hours = (TIME_TO_SEC(?) - TIME_TO_SEC(check_in_time)) / 3600 "
                + "WHERE employee_id = ? "
                + "  AND check_out_time IS NULL ";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTime(1, java.sql.Time.valueOf(checkOut));
            ps.setTime(2, java.sql.Time.valueOf(checkOut));
            ps.setString(3, empId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== LOGIN =====
    public Employees login(String user, String pass) {
        String sql = "SELECT * FROM employees WHERE user=? AND password=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                LocalDate hireDate = rs.getDate("hire_date") != null
                        ? rs.getDate("hire_date").toLocalDate()
                        : null;

                return new Employees(
                        rs.getString("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("image"),
                        rs.getString("role"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        hireDate,
                        rs.getBigDecimal("salary"),
                        rs.getString("status"),
                        rs.getString("user"), // ✅
                        rs.getString("password") // ✅
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Update check-in & check-out thu cong
     *
     */
    public boolean updateCheckInOut(
            int id,
            LocalTime checkIn,
            LocalTime checkOut
    ) throws SQLException {
        String sql
                = "UPDATE employees_working_time "
                + "SET check_in_time = ?, "
                + "    check_out_time = ?, "
                + "    total_hours = "
                + "        CASE "
                + "            WHEN TIME_TO_SEC(?) >= TIME_TO_SEC(?) "
                + "            THEN (TIME_TO_SEC(?) - TIME_TO_SEC(?)) / 3600 "
                + "            ELSE (TIME_TO_SEC(?) + 86400 - TIME_TO_SEC(?)) / 3600 "
                + "        END "
                + "WHERE id = ?";

        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTime(1, Time.valueOf(checkIn));
            ps.setTime(2, Time.valueOf(checkOut));

            ps.setTime(3, Time.valueOf(checkOut));
            ps.setTime(4, Time.valueOf(checkIn));

            ps.setTime(5, Time.valueOf(checkOut));
            ps.setTime(6, Time.valueOf(checkIn));

            ps.setTime(7, Time.valueOf(checkOut));
            ps.setTime(8, Time.valueOf(checkIn));

            ps.setInt(9, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ===== Canh bao check out =====
    public Integer getWorkingRecordId(String empId) {
        String sql
                = "SELECT id FROM employees_working_time "
                + "WHERE employee_id=? AND check_out_time IS NULL "
                + "ORDER BY date DESC LIMIT 1";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Force check-out (admin / auto checkout) - checkout
     */
    public boolean forceCheckOut(int id, LocalTime checkOut) {
        String sql
                = "UPDATE employees_working_time "
                + "SET check_out_time = ?, "
                + "    total_hours = "
                + "    (TIME_TO_SEC(?) - TIME_TO_SEC(check_in_time)) / 3600 "
                + "WHERE id = ?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTime(1, Time.valueOf(checkOut));
            ps.setTime(2, Time.valueOf(checkOut));
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ================= SALARY =================
    public boolean insertSalary(Salary s) {
        String sql
                = "INSERT INTO employees_monthly_salary "
                + "(employee_id,name, month_year, base_salary, total_hours_worked, "
                + "overtime_hours, bonus, deductions, final_salary, generated_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?,?)";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getEmployeeId());
            ps.setString(2, s.getFullName());
            ps.setDate(3, java.sql.Date.valueOf(s.getMonthYear()));
            ps.setBigDecimal(4, s.getBaseSalary());
            ps.setFloat(5, s.getTotalHours());
            ps.setFloat(6, s.getOvertime());
            ps.setBigDecimal(7, s.getBonus());
            ps.setBigDecimal(8, s.getDeductions());
            ps.setBigDecimal(9, s.getFinalSalary());
            ps.setTimestamp(10,
                    java.sql.Timestamp.valueOf(s.getGeneratedDate()));

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public int countUnpaidWorkingDays(String empId) {
        String sql
                = "SELECT COUNT(*) "
                + "FROM employees_working_time wt "
                + "WHERE wt.employee_id = ? "
                + "AND wt.date > IFNULL( "
                + "   (SELECT DATE(MAX(generated_date)) "
                + "    FROM employees_monthly_salary WHERE employee_id = ?), "
                + "   '1900-01-01' "
                + ")";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ps.setString(2, empId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public float getUnpaidTotalHours(String empId) {
        String sql
                = "SELECT IFNULL(SUM(total_hours),0) "
                + "FROM employees_working_time "
                + "WHERE employee_id = ? "
                + "AND salary_id IS NULL";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getFloat(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public float getTotalHoursByEmployeeAndMonth(String empId, String monthYear) {

        String sql
                = "SELECT IFNULL(SUM(total_hours),0) "
                + "FROM employees_working_time "
                + "WHERE employee_id = ? "
                + "AND DATE_FORMAT(date, '%Y-%m') = ?";

        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ps.setString(2, monthYear);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getFloat(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Employees getEmployeeById(String empId) {
        String sql = "SELECT * FROM employees WHERE employee_id = ?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Employees e = new Employees();
                e.setEmployeeId(rs.getString("employee_id"));
                e.setFullName(rs.getString("full_name"));
                e.setSalary(rs.getBigDecimal("salary"));
                return e;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ================= Profile =================
    public boolean updatePassword(String empId, String newPassword) {
        String sql = "UPDATE employees SET password=? WHERE employee_id=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setString(2, empId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean checkPassword(String empId, String password) {
        String sql = "SELECT 1 FROM employees WHERE employee_id=? AND password=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empId);
            ps.setString(2, password);
            return ps.executeQuery().next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAvatar(String empId, String path) {
        String sql = "UPDATE employees SET image=? WHERE employee_id=?";
        try (
                Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, path);
            ps.setString(2, empId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public String generateNextEmployeeId() {
        String sql = "SELECT MAX(employee_id) AS max_id FROM employees WHERE employee_id LIKE 'EMP%'";
        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            int next = 1;

            if (rs.next()) {
                String maxId = rs.getString("max_id"); // ví dụ EMP012
                if (maxId != null && maxId.length() >= 6) {
                    String num = maxId.substring(3); // "012"
                    next = Integer.parseInt(num) + 1;
                }
            }

            return "EMP" + String.format("%03d", next);

        } catch (Exception e) {
            e.printStackTrace();
            return "EMP001";
        }
    }

    public List<Salary> searchSalaryJoinEmployees(String keyword, String monthYear) {
        List<Salary> result = new ArrayList<>();

        String sql
                = "SELECT s.id, s.employee_id, s.month_year, s.base_salary, s.total_hours_worked, s.overtime_hours, "
                + "       s.bonus, s.deductions, s.final_salary, s.generated_date, "
                + "       e.full_name "
                + "FROM employees_monthly_salary s "
                + "JOIN employees e ON e.employee_id = s.employee_id "
                + "WHERE (? IS NULL OR DATE_FORMAT(s.month_year, '%Y-%m') = ?) "
                + "  AND (? = '' OR s.employee_id LIKE ? OR e.full_name LIKE ?) "
                + "ORDER BY s.generated_date DESC";

        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {

            String m = (monthYear == null ? null : monthYear);
            String kw = (keyword == null ? "" : keyword.trim());

            ps.setString(1, m);
            ps.setString(2, m);

            ps.setString(3, kw);
            ps.setString(4, "%" + kw + "%");
            ps.setString(5, "%" + kw + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Salary s = new Salary();
                    s.setId(rs.getInt("id"));
                    s.setEmployeeId(rs.getString("employee_id"));

                    Date d = rs.getDate("month_year");
                    s.setMonthYear(d == null ? null : d.toLocalDate());

                    s.setBaseSalary(rs.getBigDecimal("base_salary"));
                    s.setTotalHours(rs.getFloat("total_hours_worked"));
                    s.setOvertime(rs.getFloat("overtime_hours"));
                    s.setBonus(rs.getBigDecimal("bonus"));
                    s.setDeductions(rs.getBigDecimal("deductions"));
                    s.setFinalSalary(rs.getBigDecimal("final_salary"));

                    Timestamp ts = rs.getTimestamp("generated_date");
                    s.setGeneratedDate(ts == null ? null : ts.toLocalDateTime());

                    s.setFullName(rs.getString("full_name"));

                    result.add(s);
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return result;
    }

    public boolean insertOrUpdateSalary(Salary s) {
        String sql
                = "INSERT INTO employees_monthly_salary "
                + "(employee_id, name, month_year, base_salary, total_hours_worked, overtime_hours, bonus, deductions, final_salary, generated_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "name = VALUES(name), "
                + "base_salary = VALUES(base_salary), "
                + "total_hours_worked = VALUES(total_hours_worked), "
                + "overtime_hours = VALUES(overtime_hours), "
                + "bonus = VALUES(bonus), "
                + "deductions = VALUES(deductions), "
                + "final_salary = VALUES(final_salary), "
                + "generated_date = VALUES(generated_date)";

        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getEmployeeId());
            ps.setString(2, s.getFullName());

            ps.setDate(3, java.sql.Date.valueOf(s.getMonthYear().withDayOfMonth(1)));

            ps.setBigDecimal(4, s.getBaseSalary());
            ps.setFloat(5, s.getTotalHours());
            ps.setFloat(6, s.getOvertime());
            ps.setBigDecimal(7, s.getBonus());
            ps.setBigDecimal(8, s.getDeductions());
            ps.setBigDecimal(9, s.getFinalSalary());
            ps.setTimestamp(10, java.sql.Timestamp.valueOf(s.getGeneratedDate()));

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static class SalaryAggRow {

        public String employeeId;
        public LocalDate monthYear; // yyyy-MM-01
        public float totalHours;
    }

    public List<SalaryAggRow> getMonthlyHoursAgg() {
        List<SalaryAggRow> out = new ArrayList<>();

        String sql
                = "SELECT wt.employee_id, "
                + "       DATE_FORMAT(wt.date, '%Y-%m-01') AS month_year, "
                + "       IFNULL(SUM(wt.total_hours), 0) AS total_hours "
                + "FROM employees_working_time wt "
                + "GROUP BY wt.employee_id, DATE_FORMAT(wt.date, '%Y-%m') "
                + "ORDER BY month_year DESC, wt.employee_id ASC";

        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                SalaryAggRow r = new SalaryAggRow();
                r.employeeId = rs.getString("employee_id");
                r.monthYear = LocalDate.parse(rs.getString("month_year")); // yyyy-MM-01
                r.totalHours = rs.getFloat("total_hours");
                out.add(r);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return out;
    }

    public boolean updateSalaryAdjustment(String empId, LocalDate monthYear,
            BigDecimal bonus, BigDecimal deductions, BigDecimal finalSalary) {

        String sql
                = "UPDATE employees_monthly_salary "
                + "SET bonus=?, deductions=?, final_salary=? "
                + "WHERE employee_id=? AND DATE_FORMAT(month_year,'%Y-%m') = ?";

        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {

            String m = monthYear.toString().substring(0, 7); // yyyy-MM

            ps.setBigDecimal(1, bonus);
            ps.setBigDecimal(2, deductions);
            ps.setBigDecimal(3, finalSalary);
            ps.setString(4, empId);
            ps.setString(5, m);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public java.util.Map<String, Salary> getMonthlyAdjustmentsMap() {
        java.util.Map<String, Salary> map = new java.util.HashMap<>();

        String sql
                = "SELECT employee_id, month_year, bonus, deductions, generated_date "
                + "FROM employees_monthly_salary";

        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String empId = rs.getString("employee_id");
                java.sql.Date d = rs.getDate("month_year");
                LocalDate monthYear = d == null ? null : d.toLocalDate();

                Salary s = new Salary();
                s.setEmployeeId(empId);
                s.setMonthYear(monthYear);
                s.setBonus(rs.getBigDecimal("bonus"));
                s.setDeductions(rs.getBigDecimal("deductions"));

                java.sql.Timestamp ts = rs.getTimestamp("generated_date");
                s.setGeneratedDate(ts == null ? null : ts.toLocalDateTime());

                // key: empId|yyyy-MM
                String key = empId + "|" + (monthYear == null ? "" : monthYear.toString().substring(0, 7));
                map.put(key, s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return map;
    }

    public boolean insertOrUpdateSalaryKeepAdjustments(Salary s) {
        String sql
                = "INSERT INTO employees_monthly_salary "
                + "(employee_id, month_year, base_salary, total_hours_worked, overtime_hours, bonus, deductions, final_salary, generated_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "base_salary = VALUES(base_salary), "
                + "total_hours_worked = VALUES(total_hours_worked), "
                + "overtime_hours = VALUES(overtime_hours), "
                + // ✅ giữ bonus/deductions đang có
                "bonus = bonus, "
                + "deductions = deductions, "
                + "final_salary = VALUES(final_salary), "
                + "generated_date = VALUES(generated_date)";

        try (Connection con = new ConnectDB().getConnect(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getEmployeeId());
            ps.setDate(2, java.sql.Date.valueOf(s.getMonthYear()));
            ps.setBigDecimal(3, s.getBaseSalary());
            ps.setFloat(4, s.getTotalHours());
            ps.setFloat(5, s.getOvertime());
            ps.setBigDecimal(6, s.getBonus());       // insert lần đầu
            ps.setBigDecimal(7, s.getDeductions());  // insert lần đầu
            ps.setBigDecimal(8, s.getFinalSalary());
            ps.setTimestamp(9, java.sql.Timestamp.valueOf(s.getGeneratedDate()));

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
