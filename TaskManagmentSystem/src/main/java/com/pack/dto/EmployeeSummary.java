package com.pack.dto;



public class EmployeeSummary {
    private Long id;
    private String name;
    private String email;
    private long taskCount;
   

    public EmployeeSummary(Long id, String name, String email, long taskCount) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.taskCount = taskCount;
        
    }
	// Getters and setters (or use Lombok @Data if you are using Lombok)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public long getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(long taskCount) {
        this.taskCount = taskCount;
    }
}

