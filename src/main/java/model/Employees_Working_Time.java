package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Employees_Working_Time extends Employees {
    private int id;
    private LocalDate workDate;
    private LocalTime checkIn;
    private LocalTime checkOut;
    private float totalHours;

    public Employees_Working_Time(
            int id,
            String employeeId,
            String fullName,
            LocalDate workDate,
            LocalTime checkIn,
            LocalTime checkOut,
            float totalHours
    ) {
        super(employeeId, fullName, null, null, null, null, null, null);
        this.id = id;
        this.workDate = workDate;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalHours = totalHours;
    }

    public int getId() { return id; }
    public LocalDate getWorkDate() { return workDate; }
    public LocalTime getCheckIn() { return checkIn; }
    public LocalTime getCheckOut() { return checkOut; }
    public float getTotalHours() { return totalHours; }
}
