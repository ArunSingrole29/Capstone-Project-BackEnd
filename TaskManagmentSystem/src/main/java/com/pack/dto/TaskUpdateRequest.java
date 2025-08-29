package com.pack.dto;



public class TaskUpdateRequest {

    private String deadline;   // Format: yyyy-MM-dd
    private Long employeeId;

    // Default constructor
    public TaskUpdateRequest() {}

    // Parameterized constructor
    public TaskUpdateRequest(String deadline, Long employeeId) {
        this.deadline = deadline;
        this.employeeId = employeeId;
    }

    // Getter and Setter for deadline
    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    // Getter and Setter for employeeId
    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
}

