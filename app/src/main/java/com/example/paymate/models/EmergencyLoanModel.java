package com.example.paymate.models;

public class EmergencyLoanModel {

    String name,employeeID,loanAmount,paymentMode,monthsPay,interestRate,loanInterest,serviceCharge,takeHomeLoan,monthlyAmortization,loanType,status,timestamp,transactionDateTime;

    public EmergencyLoanModel() {

    }

    public EmergencyLoanModel(String name, String employeeID, String loanAmount, String paymentMode, String monthsPay, String interestRate, String loanInterest, String serviceCharge, String takeHomeLoan, String monthlyAmortization, String loanType, String status, String timestamp, String transactionDateTime) {
        this.name = name;
        this.employeeID = employeeID;
        this.loanAmount = loanAmount;
        this.paymentMode = paymentMode;
        this.monthsPay = monthsPay;
        this.interestRate = interestRate;
        this.loanInterest = loanInterest;
        this.serviceCharge = serviceCharge;
        this.takeHomeLoan = takeHomeLoan;
        this.monthlyAmortization = monthlyAmortization;
        this.loanType = loanType;
        this.status = status;
        this.timestamp = timestamp;
        this.transactionDateTime = transactionDateTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmployeeID() {
        return employeeID;
    }

    public void setEmployeeID(String employeeID) {
        this.employeeID = employeeID;
    }

    public String getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(String loanAmount) {
        this.loanAmount = loanAmount;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getMonthsPay() {
        return monthsPay;
    }

    public void setMonthsPay(String monthsPay) {
        this.monthsPay = monthsPay;
    }

    public String getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(String interestRate) {
        this.interestRate = interestRate;
    }

    public String getLoanInterest() {
        return loanInterest;
    }

    public void setLoanInterest(String loanInterest) {
        this.loanInterest = loanInterest;
    }

    public String getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(String serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public String getTakeHomeLoan() {
        return takeHomeLoan;
    }

    public void setTakeHomeLoan(String takeHomeLoan) {
        this.takeHomeLoan = takeHomeLoan;
    }

    public String getMonthlyAmortization() {
        return monthlyAmortization;
    }

    public void setMonthlyAmortization(String monthlyAmortization) {
        this.monthlyAmortization = monthlyAmortization;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getTransactionDateTime() {
        return transactionDateTime;
    }

    public void setTransactionDateTime(String transactionDateTime) {
        this.transactionDateTime = transactionDateTime;
    }
}
