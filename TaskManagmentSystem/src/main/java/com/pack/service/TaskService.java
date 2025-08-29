package com.pack.service;


import com.pack.entity.Task;

import com.pack.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepo;

    public TaskService(TaskRepository taskRepo) {
        this.taskRepo = taskRepo;
    }

    public List<Task> getAllTasksWithOverdueUpdate() {
        List<Task> tasks = taskRepo.findAll();
        persistOverdue(tasks);
        return tasks;
    }

    public List<Task> getEmployeeTasksWithOverdueUpdate(Long employeeId) {
        List<Task> tasks = taskRepo.findByEmployeeId(employeeId);
        persistOverdue(tasks);
        return tasks;
    }

    private void persistOverdue(List<Task> tasks) {
        LocalDate today = LocalDate.now();
        for (Task t : tasks) {
            if ("Pending".equalsIgnoreCase(t.getStatus())
                    && t.getDeadline() != null
                    && today.isAfter(t.getDeadline())) {
                t.setStatus("Overdue");
                taskRepo.save(t);
            }
        }
    }
}
