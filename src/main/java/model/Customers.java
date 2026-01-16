/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDateTime;

public class Customers {

    private int id;
    private String name;
    private String phone;
    private String email;
    private int points;
    private LocalDateTime registerDate;

    public Customers() {
    }

    public Customers(int id, String name, String phone, String email, int points, LocalDateTime registerDate) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.points = points;
        this.registerDate = registerDate;
    }
    
    public String getMembershipLevel() {
    if (points >= 2000) {
        return "Platinum";
    } else if (points >= 1000) {
        return "Gold";
    } else if (points >= 200) {
        return "Silver";
    } else {
        return "Normal";
    }
}


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }

    public LocalDateTime getRegisterDate() { return registerDate; }
    public void setRegisterDate(LocalDateTime registerDate) { this.registerDate = registerDate; }

    @Override
    public String toString() {
        return name;
    }
}
