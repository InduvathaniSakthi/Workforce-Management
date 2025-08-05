# Workforce Management API - Submission

## Project Overview
This is a complete Spring Boot workforce management API that handles task assignment, priority management, and activity tracking using in-memory storage. The application provides comprehensive REST APIs for managing tasks and staff with proper activity logging and bug fixes as requested.

## Key Features Implemented

### Part 0: Project Setup & Structuring ✅
- ✅ Complete Spring Boot project with Gradle build system
- ✅ Professional project structure following Spring Boot conventions
- ✅ Proper separation of concerns with controllers, services, models, and DTOs
- ✅ MapStruct for object mapping and Lombok for boilerplate reduction
- ✅ Comprehensive dependency management

### Part 1: Bug Fixes ✅
- ✅ **Bug 1 - Task Re-assignment Creates Duplicates**: Fixed the `assign-by-ref` endpoint to properly cancel old tasks when reassigning by customer reference
- ✅ **Bug 2 - Cancelled Tasks Clutter the View**: Modified all task fetching endpoints to exclude cancelled tasks from results

### Part 2: New Features ✅
- ✅ **Smart Daily Task View**: Enhanced date range filtering to include both tasks started in range AND active tasks from before the range
- ✅ **Task Priority System**: Complete priority management with HIGH/MEDIUM/LOW levels and priority change endpoint
- ✅ **Task Comments & Activity History**: Full activity logging with chronological sorting for complete audit trails

## API Endpoints

### Task Management
- `POST /api/tasks` - Create new task
- `GET /api/tasks` - Get all tasks
- `GET /api/tasks/date-range` - Smart daily task view with date filtering
- `GET /api/tasks/staff/{staffId}` - Get tasks by staff (excludes cancelled)
- `GET /api/tasks/priority/{priority}` - Get tasks by priority level
- `GET /api/tasks/{taskId}` - Get detailed task with activities and comments
- `PUT /api/tasks/{taskId}/priority` - Update task priority
- `PUT /api/tasks/{taskId}/assign` - Assign/reassign task
- `PUT /api/tasks/assign-by-ref/{customerReference}` - Assign by customer reference (with bug fix)
- `PUT /api/tasks/{taskId}/status` - Update task status
- `POST /api/tasks/{taskId}/comments` - Add comment to task

### Staff Management
- `GET /api/staff` - Get all active staff
- `GET /api/staff/{staffId}` - Get staff details
- `POST /api/staff` - Create new staff member
- `DELETE /api/staff/{staffId}` - Deactivate staff member

## Technical Implementation

### Architecture
- **Java 17** with **Spring Boot 3.0.4**
- **Gradle** build system with proper dependency management
- **In-memory storage** using ConcurrentHashMap for thread safety
- **RESTful API design** with proper HTTP methods and status codes
- **Comprehensive activity logging** for all task operations
- **Proper error handling** and validation

### Data Models
- **Task**: Core entity with status, priority, dates, and assignments
- **Staff**: Employee information with active/inactive status
- **TaskActivity**: Audit trail for all task operations
- **TaskComment**: User collaboration and communication
- **Enums**: TaskStatus, TaskPriority, ActivityType for type safety

### Key Bug Fixes
1. **Duplicate Task Creation**: The `assign-by-ref` endpoint now properly cancels existing tasks with the same customer reference when reassigning
2. **Cancelled Task Filtering**: All task retrieval endpoints now exclude cancelled tasks from results

### New Features Highlights
1. **Smart Daily View**: Date range queries now return both tasks started in range AND active tasks from before the range
2. **Priority Management**: Complete priority system with change tracking and dedicated endpoints
3. **Activity History**: Comprehensive logging of all task operations with chronological sorting
4. **Comments System**: Full commenting functionality with author tracking

## Running the Application

1. Ensure Java 17 is installed
2. Navigate to project directory
3. Run: `./gradlew bootRun`
4. Application will start on port 8000
5. Use API client (Postman/Insomnia) to test endpoints

## Sample Staff (Pre-initialized)
The application comes with sample staff members for immediate testing:
- John Smith (Sales Representative)
- Jane Doe (Operations Specialist)  
- Mike Johnson (Senior Sales Representative)
- Sarah Wilson (Operations Manager)
- David Brown (Team Lead)

---

### 1. Link to your Public GitHub Repository
[Your GitHub Repository URL Here]

### 2. Link to your Video Demonstration
(Please ensure the link is publicly accessible)
[Your Google Drive, Loom, or YouTube Link Here]
