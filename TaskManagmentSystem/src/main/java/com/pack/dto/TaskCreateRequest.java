package com.pack.dto;



public class TaskCreateRequest {
    public String title;
    public String description;
    public Long employeeId;     // assign at create-time
    public String deadline;     // "YYYY-MM-DD"
}

