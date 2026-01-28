/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ckid;

import model.Employees;

/**
 *
 * @author Windows
 */
public class SessionController {
    private static Employees current;

    public static void set(Employees e) {
        current = e;
    }

    public static Employees get() {
        return current;
    }

    public static void clear() {
        current = null;
    }

    public static boolean isLoggedIn() {
        return current != null;
    }
}
