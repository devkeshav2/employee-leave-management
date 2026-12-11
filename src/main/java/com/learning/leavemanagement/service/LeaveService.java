package com.learning.leavemanagement.service;

import com.learning.leavemanagement.dto.CreateLeaveRequest;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class LeaveService {

    private final RuntimeService runtimeService;

    public LeaveService(RuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    public String startLeaveProcess(CreateLeaveRequest request) {

        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        Map<String, Object> variables = new HashMap<>();

        variables.put("employeeName", request.employeeName());
        variables.put("leaveType", request.leaveType());
        variables.put("startDate", request.startDate().toString());
        variables.put("endDate", request.endDate().toString());
        variables.put("reason", request.reason());

        ProcessInstance processInstance =
                runtimeService.startProcessInstanceByKey(
                        "leaveRequestProcess",
                        variables
                );

        return processInstance.getId();
    }
}