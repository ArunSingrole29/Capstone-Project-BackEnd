package com.pack.controller;


import com.pack.dto.EmployeeSummary;
import com.pack.dto.ManagerLoginRequest;
import com.pack.dto.TaskAssignRequest;
import com.pack.dto.TaskCreateRequest;
import com.pack.dto.TaskUpdateRequest;
import com.pack.entity.Employee;
import com.pack.entity.Task;
import com.pack.repository.EmployeeRepository;
import com.pack.repository.TaskRepository;
import com.pack.security.ManagerAuth;
import com.pack.service.TaskService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager")
@CrossOrigin(origins = "http://localhost:4200")
public class ManagerController {

    private final ManagerAuth auth;
    private final TaskRepository taskRepo;
    private final EmployeeRepository empRepo;
    private final TaskService taskService;

    public ManagerController(ManagerAuth auth, TaskRepository taskRepo, EmployeeRepository empRepo, TaskService taskService) {
        this.auth = auth;
        this.taskRepo = taskRepo;
        this.empRepo = empRepo;
        this.taskService = taskService;
    }

    // Hardcoded login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody ManagerLoginRequest req) {
        String username = req.getUsername();
        String password = req.getPassword();

        if (auth.authenticate(username, password)) {
            return ResponseEntity.ok(Map.of(
                "username", username,
                "role", "manager"
            ));
        } else {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
    }


    // Create task (and assign immediately)
    @PostMapping("/tasks")
    public ResponseEntity<?> createTask(@RequestBody TaskCreateRequest req) {
        Task t = new Task();
        if (req.title == null || req.title.isBlank()) {
            return ResponseEntity.badRequest().body("Title is required");
        }
        t.setTitle(req.title);
        t.setDescription(req.description);

        if (req.employeeId != null) {
            Employee e = empRepo.findById(req.employeeId).orElse(null);
            if (e == null) return ResponseEntity.badRequest().body("Employee not found");
            t.setEmployee(e);
            t.setAssignedDate(LocalDate.now());
            t.setStatus("Pending");
        }

        if (req.deadline != null && !req.deadline.isBlank()) {
            t.setDeadline(LocalDate.parse(req.deadline));
        }

        return ResponseEntity.ok(taskRepo.save(t));
    }

    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<?> updateTask(@PathVariable Long taskId, @RequestBody TaskUpdateRequest req) {
        Task t = taskRepo.findById(taskId).orElse(null);
        if (t == null) return ResponseEntity.notFound().build();

        // Update deadline if provided
        if (req.getDeadline() != null && !req.getDeadline().isBlank()) {
            t.setDeadline(LocalDate.parse(req.getDeadline()));
        }

        // Update employee if provided
        if (req.getEmployeeId() != null) {
            Employee emp = empRepo.findById(req.getEmployeeId()).orElse(null);
            if (emp != null) {
                t.setEmployee(emp);
            }
        }

        return ResponseEntity.ok(taskRepo.save(t));
    }


   

    // Delete task
    @DeleteMapping("/tasks/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable Long taskId) {
        if (!taskRepo.existsById(taskId)) return ResponseEntity.notFound().build();
        taskRepo.deleteById(taskId);
        return ResponseEntity.ok("Task deleted");
    }

    // List all tasks (auto-persist overdue)
    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        return taskService.getAllTasksWithOverdueUpdate();
    }
    
 // View all employees with their task count
    @GetMapping("/employees")
    public ResponseEntity<List<EmployeeSummary>> getAllEmployees() {
        List<Employee> employees = empRepo.findAll();

        List<EmployeeSummary> result = employees.stream()
                .map(e -> new EmployeeSummary(
                        e.getId(),
                        e.getName(),
                        e.getUsername(),
                        taskRepo.countByEmployeeId(e.getId()) // 0 if no tasks
                ))
                .toList();

        return ResponseEntity.ok(result);
    }

}

