
package com.learning.leavemanagement.controller;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.task.api.Task;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bpmn")
public class BpmnExecutionController {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;

    public BpmnExecutionController(
            RuntimeService runtimeService,
            TaskService taskService,
            HistoryService historyService) {
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.historyService = historyService;
    }

    @GetMapping("/process/{processInstanceId}/progress")
    public Map<String, Object> getProgress(
            @PathVariable String processInstanceId) {

        var runtimeInstance = runtimeService
                .createProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        var historicInstance = historyService
                .createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (runtimeInstance == null && historicInstance == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Process instance not found"
            );
        }

        List<String> completedActivityIds = historyService
                .createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .finished()
                .list()
                .stream()
                .map(HistoricActivityInstance::getActivityId)
                .distinct()
                .toList();

        List<Task> activeTasks = taskService
                .createTaskQuery()
                .processInstanceId(processInstanceId)
                .list();

        List<String> activeActivityIds = activeTasks.stream()
                .map(Task::getTaskDefinitionKey)
                .distinct()
                .toList();

        List<Map<String, String>> taskDetails = activeTasks.stream()
                .map(task -> Map.of(
                        "taskId", task.getId(),
                        "taskName", task.getName(),
                        "activityId", task.getTaskDefinitionKey()
                ))
                .toList();

        return Map.of(
                "processInstanceId", processInstanceId,
                "status", runtimeInstance == null
                        ? "COMPLETED" : "RUNNING",
                "completedActivityIds", completedActivityIds,
                "activeActivityIds", activeActivityIds,
                "activeTasks", taskDetails
        );
    }

    @PostMapping("/process/{processInstanceId}/complete-current-task")
    public Map<String, String> completeCurrentTask(
            @PathVariable String processInstanceId) {

        Task task = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (task == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No pending task found for this process"
            );
        }

        taskService.complete(task.getId());

        return Map.of(
                "message", "Task completed successfully",
                "completedTask", task.getName(),
                "taskId", task.getId()
        );
    }

}
