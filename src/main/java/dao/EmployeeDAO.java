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
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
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
        String sql = "SELECT * FROM employees WHERE status='active'";
        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                LocalDate hireDate = rs.getDate("hire_date") != null
                        ? rs.getDate("hire_date").toLocalDate()
                        : null;

                list.add(new Employees(
                    rs.getString("employee_id"),
                    rs.getString("full_name"),
                    rs.getString("image"), // ✅ SỬA Ở ĐÂY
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
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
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
        String sql =
            "INSERT INTO employees " +
            "(employee_id, full_name, image, role, phone, email, hire_date, salary, status, user, password) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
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
        String sql =
            "UPDATE employees SET employee_id=?, full_name=?, image=?, role=?, phone=?, email=?, " +
            "hire_date=?, salary=?, status=?, user=?, password=? WHERE employee_id=?";
        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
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
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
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
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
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
    // ===== LOGIN =====
    public Employees login(String user, String pass) {
        String sql = "SELECT * FROM employees WHERE user=? AND password=?";
        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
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
                        rs.getString("role"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        hireDate,
                        rs.getBigDecimal("salary"),
                        rs.getString("status")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateCheckOut(String empId, LocalTime checkOut) {
        String sql =
            "UPDATE employees_working_time " +
            "SET check_out_time = ?, " +
            "    total_hours = (TIME_TO_SEC(?) - TIME_TO_SEC(check_in_time)) / 3600 " +
            "WHERE employee_id = ? " +
            "  AND check_out_time IS NULL " +
            "ORDER BY id DESC " +
            "LIMIT 1";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setTime(1, java.sql.Time.valueOf(checkOut));
            ps.setTime(2, java.sql.Time.valueOf(checkOut));
            ps.setString(3, empId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public List<Employees_Working_Time> getAllWorkingTime() {
        List<Employees_Working_Time> list = new ArrayList<>();

        String sql =
            "SELECT wt.id, wt.employee_id, e.full_name, " +
            "       wt.date, wt.check_in_time, wt.check_out_time, wt.total_hours " +
            "FROM employees_working_time wt " +
            "JOIN employees e ON wt.employee_id = e.employee_id " +
            "ORDER BY wt.date DESC, wt.id DESC";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                list.add(new Employees_Working_Time(
                    rs.getInt("id"),
                    rs.getString("employee_id"),
                    rs.getString("full_name"), // 🔥 lấy từ employees
                    rs.getDate("date").toLocalDate(),
                    rs.getTime("check_in_time").toLocalTime(),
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
        String sql =
            "SELECT COUNT(*) FROM employees_working_time " +
            "WHERE employee_id=? AND check_out_time IS NULL";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Employees_Working_Time> searchWorkingTimeByName(String name) {
        List<Employees_Working_Time> list = new ArrayList<>();

        String sql =
            "SELECT wt.id, wt.employee_id, e.full_name, wt.date, " +
            "       wt.check_in_time, wt.check_out_time, wt.total_hours " +
            "FROM employees_working_time wt " +
            "JOIN employees e ON wt.employee_id = e.employee_id " +
            "WHERE e.full_name LIKE ? " +
            "ORDER BY wt.date DESC, wt.id DESC";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Employees_Working_Time wt = new Employees_Working_Time(
                    rs.getInt("id"),
                    rs.getString("employee_id"),
                    rs.getString("full_name"),
                    rs.getDate("date").toLocalDate(),
                    rs.getTime("check_in_time").toLocalTime(),
                    rs.getTime("check_out_time") != null
                            ? rs.getTime("check_out_time").toLocalTime()
                            : null,
                    rs.getFloat("total_hours")
                );
                list.add(wt);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }


    public boolean updateCheckInOut(
        int id,
        LocalTime checkIn,
        LocalTime checkOut
    ) {
        String sql =
            "UPDATE employees_working_time " +
            "SET check_in_time = ?, " +
            "    check_out_time = ?, " +
            "    total_hours = " +
            "        CASE " +
            "            WHEN TIME_TO_SEC(?) >= TIME_TO_SEC(?) " +
            "            THEN (TIME_TO_SEC(?) - TIME_TO_SEC(?)) / 3600 " +
            "            ELSE (TIME_TO_SEC(?) + 86400 - TIME_TO_SEC(?)) / 3600 " +
            "        END " +
            "WHERE id = ?";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setTime(1, Time.valueOf(checkIn));
            ps.setTime(2, Time.valueOf(checkOut));

            // CASE
            ps.setTime(3, Time.valueOf(checkOut));
            ps.setTime(4, Time.valueOf(checkIn));

            // cùng ngày
            ps.setTime(5, Time.valueOf(checkOut));
            ps.setTime(6, Time.valueOf(checkIn));

            // qua ngày (+24h = 86400s)
            ps.setTime(7, Time.valueOf(checkOut));
            ps.setTime(8, Time.valueOf(checkIn));

            ps.setInt(9, id);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean insertCheckIn(
            String empId,
            String fullName,
            LocalDate date,
            LocalTime checkIn
    ) {
        String sql =
            "INSERT INTO employees_working_time " +
            "(employee_id, date, check_in_time) " +
            "VALUES (?,?,?)";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, empId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(checkIn));
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    public boolean updateCheckInOut(
            int id,
            LocalDate date,
            LocalTime checkIn,
            LocalTime checkOut
    ) {
        // ⛔ chặn âm ngay từ đầu
        if (checkOut.isBefore(checkIn)) {
            return false;
        }

        String sql =
            "UPDATE employees_working_time " +
            "SET date = ?, " +
            "    check_in_time = ?, " +
            "    check_out_time = ?, " +
            "    total_hours = (TIME_TO_SEC(?) - TIME_TO_SEC(?)) / 3600 " +
            "WHERE id = ?";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setDate(1, Date.valueOf(date));
            ps.setTime(2, Time.valueOf(checkIn));
            ps.setTime(3, Time.valueOf(checkOut));
            ps.setTime(4, Time.valueOf(checkOut));
            ps.setTime(5, Time.valueOf(checkIn));
            ps.setInt(6, id);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }



    
    
    

   
    // ================= SALARY =================
    public boolean insertSalary(Salary s) {
        String sql =
            "INSERT INTO employees_monthly_salary " +
            "(employee_id, month_year, base_salary, total_hours_worked, " +
            "overtime_hours, bonus, deductions, final_salary, generated_date) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, s.getEmployeeId());
            ps.setDate(2, java.sql.Date.valueOf(s.getMonthYear())); 
            ps.setBigDecimal(3, s.getBaseSalary());
            ps.setFloat(4, s.getTotalHours());
            ps.setFloat(5, s.getOvertime());
            ps.setBigDecimal(6, s.getBonus());
            ps.setBigDecimal(7, s.getDeductions());
            ps.setBigDecimal(8, s.getFinalSalary());
            ps.setTimestamp(9,
                    java.sql.Timestamp.valueOf(s.getGeneratedDate()));

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }










    public int countUnpaidWorkingDays(String empId) {
        String sql =
            "SELECT COUNT(*) " +
            "FROM employees_working_time wt " +
            "WHERE wt.employee_id = ? " +
            "AND wt.date > IFNULL( " +
            "   (SELECT DATE(MAX(generated_date)) " +
            "    FROM employees_monthly_salary WHERE employee_id = ?), " +
            "   '1900-01-01' " +
            ")";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, empId);
            ps.setString(2, empId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }


    public float getUnpaidTotalHours(String empId) {
        String sql =
            "SELECT IFNULL(SUM(total_hours),0) " +
            "FROM employees_working_time " +
            "WHERE employee_id = ? " +
            "AND salary_id IS NULL";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, empId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getFloat(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public float getTotalHoursByEmployeeAndMonth(String empId, String monthYear) {

        String sql =
            "SELECT IFNULL(SUM(total_hours),0) " +
            "FROM employees_working_time " +
            "WHERE employee_id = ? " +
            "AND DATE_FORMAT(date, '%Y-%m') = ?";

        try (
            Connection con = new ConnectDB().getConnect();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, empId);
            ps.setString(2, monthYear);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getFloat(1);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }



   



    
}