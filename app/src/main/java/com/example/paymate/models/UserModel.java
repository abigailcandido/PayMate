package com.example.paymate.models;

public class UserModel {

    String name,first,initial,last,employeeID,basicSalary,dateHired,password,userType,dateRegistered,timestamp;

    public UserModel() {

    }

    public UserModel(String name, String first, String initial, String last, String employeeID, String basicSalary, String dateHired, String password, String userType, String dateRegistered, String timestamp) {
        this.name = name;
        this.first = first;
        this.initial = initial;
        this.last = last;
        this.employeeID = employeeID;
        this.basicSalary = basicSalary;
        this.dateHired = dateHired;
        this.password = password;
        this.userType = userType;
        this.dateRegistered = dateRegistered;
        this.timestamp = timestamp;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFirst() {
        return first;
    }

    public void setFirst(String first) {
        this.first = first;
    }

    public String getInitial() {
        return initial;
    }

    public void setInitial(String initial) {
        this.initial = initial;
    }

    public String getLast() {
        return last;
    }

    public void setLast(String last) {
        this.last = last;
    }

    public String getEmployeeID() {
        return employeeID;
    }

    public void setEmployeeID(String employeeID) {
        this.employeeID = employeeID;
    }

    public String getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(String basicSalary) {
        this.basicSalary = basicSalary;
    }

    public String getDateHired() {
        return dateHired;
    }

    public void setDateHired(String dateHired) {
        this.dateHired = dateHired;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getDateRegistered() {
        return dateRegistered;
    }

    public void setDateRegistered(String dateRegistered) {
        this.dateRegistered = dateRegistered;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
