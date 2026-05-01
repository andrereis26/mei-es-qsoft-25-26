# JHipster JDL Usage Guide

## Overview
This directory contains a JDL (JHipster Domain Language) file extracted from the Part1 project. This file can be used to generate a new JHipster application with the same domain model.

## File Description
- **project-management.jdl**: Complete domain model definition including entities, relationships, enums, and configuration

## Extracted Domain Model

### Entities
1. **User**: Using JHipster's built-in User entity (with login, email, authorities)
2. **Project**: Projects managed by managers with budget tracking
3. **Task**: Tasks assigned to employees within projects
4. **WorkLog**: Time tracking entries for tasks
5. **Report**: Project reports with financial metrics
6. **ReportComment**: Comments for reports

### Relationships
- Project → User (manager, using JHipster's built-in User with 'login' field)
- Task → Project
- Task → User (assigned employee, using 'login' field)
- WorkLog → Task
- WorkLog → User (employee, using 'login' field)
- Report → Project (OneToOne)
- Report → ReportComment (OneToMany)

### Enums
- **UserRole**: ADMIN, MANAGER, EMPLOYEE (for use with JHipster's Authority system)
- **TaskStatus**: PENDING, IN_PROGRESS, COMPLETED, CANCELLED

## User Management

### JHipster Built-in User
This application uses JHipster's built-in User entity, which provides:
- **login**: Username field (equivalent to Part1's 'username')
- **email**: User's email address
- **firstName**: User's first name
- **lastName**: User's last name
- **activated**: Account activation status
- **authorities**: Role-based access control

### UserRole Integration
The UserRole enum (ADMIN, MANAGER, EMPLOYEE) should be mapped to JHipster authorities:
- Map `ADMIN` to `ROLE_ADMIN` authority
- Map `MANAGER` to `ROLE_MANAGER` authority
- Map `EMPLOYEE` to `ROLE_EMPLOYEE` authority

You can create these authorities in the database or use JHipster's user management UI to assign roles to users.

## How to Use

### Prerequisites
1. Install JHipster:
   ```bash
   npm install -g generator-jhipster
   ```

2. Ensure you have Java 17 and Node.js 18+ installed

### Generate the Application

#### Generate in current directory
```bash
# Navigate to the desired directory
cd Part2/project

# Import and generate
jhipster jdl ../jhipster-base/project-management.jdl
```

### Post-Generation Steps

1. **Install dependencies**:
   ```bash
   npm install
   ```

2. **Start the development database** (if using Docker):
   ```bash
   docker-compose -f src/main/docker/postgresql.yml up -d
   ```

3. **Run the application**:
   ```bash
   ./mvnw
   ```

4. **In another terminal, start the frontend**:
   ```bash
   npm start
   ```

5. **Access the application**:
   - Frontend: http://localhost:9000
   - API docs: http://localhost:8080/admin/docs
   - **Note**: The same pages available on the frontend (port 9000) can also be accessed via port 8080. 
   The frontend server (port 9000) proxies requests to the backend (port 8080). The 8080 serves production-ready static content, while 9000 is for development with hot-reloading.

### To regenerate after changes to the JDL (careful)
1. Run the command:
   ```bash
   jhipster import-jdl ../jhipster-base/project-management.jdl
   ```
 2. ⚠️ This will ask to overwrite existing files. Confirm to proceed. Be careful as this will overwrite custom changes made to generated files, like the db migration files (master.xml). ⚠️

## Key Features Generated

### Backend
- Spring Boot REST API
- JPA entities with relationships
- Repository layer
- Service layer with DTOs
- MapStruct mappers
- JWT authentication
- OpenAPI/Swagger documentation

### Frontend
- React application
- CRUD operations for all entities
- Pagination support
- Authentication/authorization
- Responsive design

## Customization Notes

### Differences from Part1 Project
The generated JHipster application will have a standard JHipster structure, which differs from the custom implementation in Part1:

1. **User Management**: Uses JHipster's built-in User entity instead of a custom User entity.
   - JHipster User has `login` field (equivalent to Part1's `username`)
   - Authentication and user management features are included out-of-the-box
   - Use JHipster's Authority system with ROLE_ADMIN, ROLE_MANAGER, ROLE_EMPLOYEE
2. **Authentication**: Uses JHipster's JWT authentication with complete user registration, password reset, and profile management.
3. **Structure**: Follows JHipster conventions for package structure.
4. **ReportComment**: Generated as a separate entity (in Part1 it was an `@Embeddable`).
5. **DTOs and Mappers**: All entities use DTOs with MapStruct for mapping.

### Recommended Modifications
After generation, you may want to:

1. **Set up user authorities**: Add ROLE_ADMIN, ROLE_MANAGER, ROLE_EMPLOYEE to the authority table
2. **Implement role-based access control**: Use `@PreAuthorize` annotations in your services:
   ```java
   @PreAuthorize("hasAuthority('ROLE_MANAGER')")
   public ProjectDTO createProject(ProjectDTO projectDTO) {
       // Only managers can create projects
   }
   ```
3. Review and adjust validation rules
4. Add custom business logic in service classes
5. Implement the ReportComment as an embedded collection if desired (optional)
6. Add custom endpoints for specific business operations

### Using the Authority System
In your application code, check user roles like this:

**Backend (Java):**
```java
// In a service or controller
boolean isManager = SecurityUtils.hasCurrentUserThisAuthority("ROLE_MANAGER");

// In Spring Security annotations
@PreAuthorize("hasAnyAuthority('ROLE_MANAGER', 'ROLE_ADMIN')")
```

**Frontend (React/TypeScript):**
```typescript
import { hasAnyAuthority } from 'app/shared/auth/private-route';

const isManager = hasAnyAuthority(account.authorities, ['ROLE_MANAGER', 'ROLE_ADMIN']);

{isManager && <Button>Create Project</Button>}
```

## Additional Resources
- [JHipster Documentation](https://www.jhipster.tech/)
- [JDL Reference](https://www.jhipster.tech/jdl/)
- [Entity Relationships](https://www.jhipster.tech/managing-relationships/)

## Notes
- Uses JHipster's built-in User entity with 'login' field for all user relationships
- The UserRole enum is available for mapping to JHipster authorities (ROLE_ADMIN, ROLE_MANAGER, ROLE_EMPLOYEE)
- The JDL uses pagination for main entities (Project, Task, WorkLog, Report)
- All entities use DTOs with MapStruct for mapping
- Service classes are generated for all entities
- Filtering is enabled for main entities
- The application is configured as a monolith with React frontend
- Complete user management (registration, password reset, profile) is included out-of-the-box
