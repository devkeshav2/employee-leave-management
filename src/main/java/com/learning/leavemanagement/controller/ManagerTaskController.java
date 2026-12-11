
package com.learning.leavemanagement.controller;

import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/manager/tasks")
public class ManagerTaskController {

    private final TaskService taskService;

    public ManagerTaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // 1. Manager Inbox
    @GetMapping
    public List<TaskInboxItem> getManagerTasks(
            @RequestParam String managerId) {

        Map<String, Task> tasks = new LinkedHashMap<>();

        // Tasks available to the manager group
        taskService.createTaskQuery()
                .taskCandidateGroup("managers")
                .list()
                .forEach(task -> tasks.put(task.getId(), task));

        // Tasks already claimed by this manager
        taskService.createTaskQuery()
                .taskAssignee(managerId)
                .list()
                .forEach(task -> tasks.put(task.getId(), task));

        return tasks.values().stream().map(task -> new TaskInboxItem(
                task.getId(),
                task.getName(),
                task.getTaskDefinitionKey(),
                task.getProcessInstanceId(),
                task.getAssignee(),
                taskService.getVariable(task.getId(), "employeeName"),
                taskService.getVariable(task.getId(), "leaveType"),
                taskService.getVariable(task.getId(), "startDate"),
                taskService.getVariable(task.getId(), "endDate"),
                taskService.getVariable(task.getId(), "reason")
        )).toList();
    }

    // 2. Claim Task
    @PostMapping("/{taskId}/claim")
    public Map<String, String> claimTask(
            @PathVariable String taskId,
            @RequestParam String managerId) {

        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .taskCandidateGroup("managers")
                .singleResult();

        if (task == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Task is not available for claiming"
            );
        }

        if (task.getAssignee() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Task has already been claimed"
            );
        }

        taskService.claim(taskId, managerId);

        return Map.of(
                "message", "Task claimed successfully",
                "taskId", taskId,
                "managerId", managerId
        );
    }

    // 3. Approve or Reject Task
    @PostMapping("/{taskId}/decision")
    public Map<String, String> submitDecision(
            @PathVariable String taskId,
            @RequestParam String managerId,
            @RequestParam String decision) {

        String approvalStatus = decision.trim().toUpperCase();

        if (!approvalStatus.equals("APPROVED")
                && !approvalStatus.equals("REJECTED")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Decision must be APPROVED or REJECTED"
            );
        }

        Task task = taskService.createTaskQuery()
                .taskId(taskId)
                .taskAssignee(managerId)
                .taskDefinitionKey("managerApprovalTask")
                .singleResult();

        if (task == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Manager task not found or not assigned to you"
            );
        }

        taskService.complete(
                taskId,
                Map.of("approvalStatus", approvalStatus)
        );

        return Map.of(
                "message", "Decision submitted successfully",
                "decision", approvalStatus,
                "managerId", managerId,
                "taskId", taskId
        );
    }

    public record TaskInboxItem(
            String taskId,
            String taskName,
            String activityId,
            String processInstanceId,
            String assignee,
            Object employeeName,
            Object leaveType,
            Object startDate,
            Object endDate,
            Object reason
    ) {}
}
