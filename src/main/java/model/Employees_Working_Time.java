package model;

import java.time.LocalDateTime;
import java.time.LocalTime;


public class Employees_Working_Time extends Employees {
    private int id;
    private LocalDateTime workDateTime;
    private LocalTime checkIn;
    private LocalTime checkOut;
    private float totalHours;

    public Employees_Working_Time(
            int id,
            String employeeId,
            String fullName,
            LocalDateTime workDateTime,
            LocalTime checkIn,
            LocalTime checkOut,
            float totalHours
    ) {
        super(employeeId, fullName, null, null, null, null, null, null);
        this.id = id;
        this.workDateTime = workDateTime;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalHours = totalHours;
    }

    public int getId() { return id; }
    public LocalDateTime getWorkDateTime() { return workDateTime; }
    public LocalTime getCheckIn() { return checkIn; }
    public LocalTime getCheckOut() { return checkOut; }
    public float getTotalHours() { return totalHours; }
}