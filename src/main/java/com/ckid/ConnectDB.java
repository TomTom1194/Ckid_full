/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ckid;

import java.sql.*;

/**
 *
 * @author fullhouse
 */
public class ConnectDB {
    Connection con;

    public Connection getConnect() {

    try {
        String url = "jdbc:mysql://localhost:3306/db_ckid";
        String username = "root";
        String password = "";
        
        Class.forName("com.mysql.cj.jdbc.Driver");
        con = DriverManager.getConnection(url, username, password);
        
        System.out.println("Connect successfully");
    } catch (ClassNotFoundException ex) {
        System.out.println("Error: " + ex.getMessage());
    } catch (SQLException ex) {
        System.out.println("Error SQLException: " + ex.getMessage());
    }
    
    return con;
}

}
