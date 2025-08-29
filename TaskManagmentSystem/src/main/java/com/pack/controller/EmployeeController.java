package com.pack.controller;

import com.pack.entity.Employee;
import com.pack.entity.Task;
import com.pack.repository.EmployeeRepository;
import com.pack.repository.TaskRepository;
import com.pack.service.TaskService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employee")
@CrossOrigin(origins = "http://localhost:4200")  // allow Angular app
public class EmployeeController {

    private final EmployeeRepository empRepo;
    private final TaskRepository taskRepo;
    private final TaskService taskService;

    public EmployeeController(EmployeeRepository empRepo, TaskRepository taskRepo, TaskService taskService) {
        this.empRepo = empRepo;
        this.taskRepo = taskRepo;
        this.taskService = taskService;
    }

    // ✅ Register employee
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody Employee employee) {
        if (empRepo.findByUsername(employee.getUsername()) != null) {
            return ResponseEntity.badRequest().body("UserID already exists");
        }
        Employee saved = empRepo.save(employee);
        return ResponseEntity.ok(Map.of(
                "message", "Registered successfully",
                "employeeId", saved.getId()
            ));
    }

    // ✅ Login with JSON request body
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // find by username instead of ID
        Employee e = empRepo.findByUsername(request.getUsername());
        if (e == null) {
            return ResponseEntity.status(404).body("Employee not found");
        }
        if (!e.getPassword().equals(request.getPassword())) {
            return ResponseEntity.status(401).body("Invalid password");
        }
        return ResponseEntity.ok(Map.of(
            "message", "Employee logged in successfully",
            "employeeId", e.getId(),
            "employeeName", e.getName()
        ));
    }

    // ✅ Get employee tasks
    @GetMapping("/{employeeId}/tasks")
    public List<Task> myTasks(@PathVariable Long employeeId) {
        return taskService.getEmployeeTasksWithOverdueUpdate(employeeId);
    }

    // ✅ Employee updates task status
    @PutMapping("/{employeeId}/tasks/{taskId}/status")
    public ResponseEntity<?> updateMyTaskStatus(@PathVariable Long employeeId,
                                                @PathVariable Long taskId,
                                                @RequestParam String status) {
        Task t = taskRepo.findById(taskId).orElse(null);
        if (t == null) return ResponseEntity.notFound().build();
        if (t.getEmployee() == null || !t.getEmployee().getId().equals(employeeId)) {
            return ResponseEntity.status(403).body("Not your task");
        }
        if (!"Completed".equalsIgnoreCase(status)) {
            return ResponseEntity.badRequest().body("Employee can only set status to 'Completed'");
        }
        t.setStatus("Completed");
        return ResponseEntity.ok(taskRepo.save(t));
    }

    // ✅ DTO for login
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
    
 // ✅ Get employee details
    @GetMapping("/{employeeId}")
    public ResponseEntity<?> getEmployee(@PathVariable Long employeeId) {
        Employee e = empRepo.findById(employeeId).orElse(null);
        if (e == null) return ResponseEntity.status(404).body("Employee not found");
        // Return only id and name
        return ResponseEntity.ok(new EmployeeDTO(e.getId(), e.getName()));
    }

    // ✅ DTO for frontend
    public static class EmployeeDTO {
        private Long id;
        private String username;

        public EmployeeDTO(Long id, String username) {
            this.id = id;
            this.username = username;
        }

        public Long getId() { return id; }
        public String getUsername() { return username; }
    }
 
    
}
