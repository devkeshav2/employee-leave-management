package com.learning.leavemanagement.controller;

import com.learning.leavemanagement.dto.CreateLeaveRequest;
import com.learning.leavemanagement.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    public Map<String, String> createLeave(
            @Valid @RequestBody CreateLeaveRequest request) {

        String processInstanceId =
                leaveService.startLeaveProcess(request);

        return Map.of(
                "message", "Leave request submitted successfully",
                "processInstanceId", processInstanceId
        );
    }

}