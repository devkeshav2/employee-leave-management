# Employee Leave Management System

A workflow-driven Employee Leave Management System built using **Java 21, Spring Boot, Flowable BPMN, and PostgreSQL**.

The application automates the employee leave approval process using BPMN workflows. Employees can submit leave requests, managers can view and claim pending tasks, and leave requests can be approved or rejected through a workflow-driven approval process.

## 1. Project Overview

The goal of this project is to understand and implement business process management (BPM) using Flowable and Spring Boot.

Instead of implementing the entire approval process using conditional statements and tightly coupled service methods, we use BPMN to model the workflow and let the process engine manage its execution.

### Key Objectives

- Understand BPMN fundamentals and workflow automation.
- Implement workflow orchestration using Flowable.
- Integrate Flowable with Spring Boot.
- Manage human tasks and task assignments.
- Implement manager approval and rejection.
- Track workflow execution visually.
- Persist workflow and application data in PostgreSQL.
- Follow production-oriented backend development practices.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming language |
| Spring Boot 4.2.0 | REST API and application framework |
| Flowable 8.0.0 | BPMN process engine |
| PostgreSQL | Database |
| Maven | Dependency management and build |
| IntelliJ IDEA | Development environment |
| Postman | API testing |
| bpmn-js | BPMN workflow visualization |
| Git | Version control |

## 3. Application Architecture

The application follows a layered backend architecture.

```text
             EMPLOYEE / MANAGER
                     |
                     |
                  POSTMAN
                     |
                     |
              REST CONTROLLERS
                     |
          -------------------------
          |                       |
     LeaveController       ManagerTaskController
          |                       |
          |                       |
      LeaveService         Flowable TaskService
          |                       |
          -------------------------
                     |
                     |
               FLOWABLE ENGINE
                     |
          -------------------------
          |                       |
      RuntimeService          TaskService
          |                       |
          |                       |
      BPMN PROCESS          HUMAN TASKS
          |                       |
          -------------------------
                     |
                     |
                POSTGRESQL
```

Flowable manages the lifecycle of BPMN processes, including process instances, user tasks, task assignments, and process variables.

## 4. Implemented Features

### 4.1 BPMN Process Deployment

- Created the leave request BPMN process.
- Configured automatic BPMN deployment.
- Deployed the process using Flowable.
- Verified process definitions in PostgreSQL.

Process definition key:

`leaveRequestProcess`

### 4.2 Employee Leave Request Submission

Employees can submit leave requests with the following details:

- Employee name
- Leave type
- Start date
- End date
- Reason

Implemented request validation using Jakarta Bean Validation.

Business validation:
- Employee name is mandatory.
- Leave type is mandatory.
- Start date cannot be in the past.
- End date cannot be in the past.
- End date cannot be before start date.
- Reason is mandatory.

### 4.3 BPMN Workflow

Current workflow:

```text
          START EVENT
               |
               |
      SUBMIT LEAVE REQUEST
          (Employee)
               |
               |
       MANAGER APPROVAL
          (User Task)
               |
               |
       EXCLUSIVE GATEWAY
               |
          -------------
          |           |
       APPROVED     REJECTED
          |           |
          |           |
      APPROVED      REJECTED
        END           END
```

The exclusive gateway evaluates the `approvalStatus` process variable.

- `APPROVED` follows the approval path.
- `REJECTED` follows the rejection path.

### 4.4 Manager Task Management

Implemented manager task management using Flowable candidate groups.

Manager approval tasks are assigned to the candidate group:

`managers`

Features:

- View available manager tasks.
- Claim pending tasks.
- View tasks assigned to a particular manager.
- Prevent another manager from submitting a decision on a task assigned to someone else.
- Approve or reject claimed tasks.

### 4.5 BPMN Execution Visualization

Integrated bpmn-js to visualize the deployed BPMN process.

Implemented functionality:

- Display the BPMN diagram.
- Fetch live process execution information.
- Highlight active tasks in blue.
- Highlight completed activities in green.
- Refresh workflow execution status.
- Complete the current employee submission task through the viewer.

### 4.6 Process Variables

The following information is passed to Flowable when starting a leave process:

| Variable | Example |
|---|---|
| employeeName | Keshav |
| leaveType | CASUAL |
| startDate | 2026-12-15 |
| endDate | 2026-12-17 |
| reason | Personal work |
| approvalStatus | APPROVED / REJECTED |

These variables are available throughout the process execution.

## 5. REST API Endpoints

Base URL:

`http://localhost:8080`

### Employee APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/leaves` | Submit a new leave request |

Example request:

```json
{
  "employeeName": "Keshav",
  "leaveType": "CASUAL",
  "startDate": "2026-12-15",
  "endDate": "2026-12-17",
  "reason": "Personal work"
}
```

### Manager APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/manager/tasks?managerId=manager1` | View manager task inbox |
| POST | `/api/manager/tasks/{taskId}/claim?managerId=manager1` | Claim a manager task |
| POST | `/api/manager/tasks/{taskId}/decision?managerId=manager1&decision=APPROVED` | Submit approval or rejection |

Supported decisions:

- `APPROVED`
- `REJECTED`

### BPMN APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/bpmn/diagram` | Retrieve BPMN XML |
| GET | `/api/bpmn/process/{processInstanceId}/progress` | Retrieve process execution status |
| POST | `/api/bpmn/process/{processInstanceId}/complete-current-task` | Complete the current employee submission task |

### BPMN Viewer

Open the following URL after starting the application:

`http://localhost:8080/bpmn-viewer.html`

## 6. Database

Database: `leave_management_db`

Flowable automatically creates and manages its engine tables.

Important Flowable tables:

| Table | Purpose |
|---|---|
| `act_re_procdef` | Deployed process definitions |
| `act_re_deployment` | BPMN deployment information |
| `act_ru_task` | Active user tasks |
| `act_ru_execution` | Runtime process execution |
| `act_ru_variable` | Runtime process variables |
| `act_ru_identitylink` | User and candidate group relationships |
| `act_hi_procinst` | Historical process instances |
| `act_hi_taskinst` | Historical task information |
| `act_hi_actinst` | Historical activity execution |
| `act_hi_varinst` | Historical process variables |

## 7. Project Structure

```text
leave-management/
|
├── src/
│   └── main/
│       ├── java/
│       │   └── com/learning/leavemanagement/
│       │       ├── controller/
│       │       │   ├── LeaveController.java
│       │       │   ├── ManagerTaskController.java
│       │       │   ├── BpmnDiagramController.java
│       │       │   └── BpmnExecutionController.java
│       │       │
│       │       ├── dto/
│       │       │   └── CreateLeaveRequest.java
│       │       │
│       │       ├── exception/
│       │       │
│       │       ├── service/
│       │       │   └── LeaveService.java
│       │       │
│       │       └── LeaveManagementApplication.java
│       │
│       └── resources/
│           ├── processes/
│           │   └── leave-request.bpmn20.xml
│           │
│           ├── static/
│           │   └── bpmn-viewer.html
│           │
│           └── application.yml
│
├── pom.xml
└── README.md
```

*Note: This is the current logical structure. Update it as additional classes and packages are introduced.*

## 8. Local Setup

### Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL
- IntelliJ IDEA (or another Java IDE)
- Postman

### Step 1: Create Database

```sql
CREATE DATABASE leave_management_db;
```

### Step 2: Configure Database

Update `src/main/resources/application.yml` with your PostgreSQL credentials.

Example:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/leave_management_db
    username: postgres
    password: YOUR_PASSWORD
```

Use your actual local database credentials.

### Step 3: Build Application

```bash
mvn clean install
```

### Step 4: Run Application

```bash
mvn spring-boot:run
```

The application starts on:

`http://localhost:8080`

## 9. Testing

The application has been manually tested using Postman and PostgreSQL.

Verified scenarios:

- BPMN process deployment.
- Leave process initiation.
- Employee leave request validation.
- Employee submission task execution.
- Manager approval task creation.
- Candidate group assignment.
- Manager task claiming.
- Manager-specific task visibility.
- Approval and rejection paths.
- BPMN execution visualization.
- Process variable retrieval.
- Manager inbox leave details.

## 10. Current Development Status

### Completed

- [x] Spring Boot project setup.
- [x] PostgreSQL integration.
- [x] Flowable engine integration.
- [x] BPMN process creation and deployment.
- [x] Employee leave request submission.
- [x] Request DTO and validation.
- [x] Employee submission user task.
- [x] Manager approval user task.
- [x] Exclusive gateway.
- [x] Approval and rejection paths.
- [x] Candidate group assignment.
- [x] Manager task inbox.
- [x] Manager task claiming.
- [x] Manager-specific task access checks.
- [x] BPMN execution visualization.
- [x] Live active/completed activity highlighting.
- [x] Leave details in manager inbox.

### In Progress / Planned

- [ ] Centralized exception handling.
- [ ] Leave duration calculation.
- [ ] Working-day and holiday rules.
- [ ] Leave balance management.
- [ ] Employee and manager authentication.
- [ ] Role-based authorization using Spring Security.
- [ ] Persistent application-level leave records.
- [ ] Automated unit and integration testing.
- [ ] Docker-based deployment.
- [ ] Production-oriented workflow improvements.

## 11. Future Enhancements

Potential improvements:

1. Employee and manager authentication.
2. Role-based access control.
3. Leave balance and entitlement management.
4. Holiday calendar integration.
5. Multi-level approval workflows.
6. Email notifications.
7. Workflow history and audit trail.
8. Admin dashboard.
9. Deployment using Docker.
10. Workflow monitoring and operational metrics.

## 12. Learning Outcomes

This project is intended to develop practical knowledge of:

- BPMN 2.0 concepts.
- Workflow automation.
- Flowable process engine.
- Spring Boot integration.
- Human task lifecycle.
- Candidate users and groups.
- Task claiming and assignment.
- Exclusive gateways and conditional sequence flows.
- Process variables.
- Runtime and historical process data.
- REST API design.
- PostgreSQL integration.
- Workflow visualization.

---

**Project motto:** Understand the process → Design the workflow → Implement → Test → Improve → Document.