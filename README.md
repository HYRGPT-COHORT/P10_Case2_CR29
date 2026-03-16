# Issue Tracking System (ITS)

## Overview
The Issue Tracking System (ITS) is a microservices-based backend application built using **Spring Boot and Spring Cloud**.  
It allows project owners to create and manage issues, assign them to users, and track their progress within projects.

The system follows a **microservices architecture** with service discovery and centralized routing using an API Gateway.

---

## Architecture

The application consists of multiple independent microservices:

Client  
↓  
API Gateway  
↓  
Eureka Server (Service Discovery)  
↓  
---------------------------------  
User Service  
Project Service  
Issue Service  
---------------------------------  

### Components

**API Gateway**
- Single entry point for client requests
- Routes requests to the appropriate microservice

**Eureka Server**
- Service registry
- Allows services to discover each other dynamically

**User Service**
- Handles user registration and login
- Manages user roles (PROJECT_OWNER, ASSIGNEE)

**Project Service**
- Manages project information

**Issue Service**
- Manages issue creation, updates, and assignments
- Communicates with other services using Feign clients

---

## Technologies Used

- Java 17  
- Spring Boot  
- Spring Cloud  
- Spring Data JPA  
- Hibernate  
- MySQL  
- Feign Client  
- Eureka Server  
- Spring Cloud Gateway  
- ModelMapper  
- Lombok  
- Swagger / OpenAPI  

---

## Features

### Issue Management
- Create issues
- Update issues
- Retrieve issue details
- Assign issues to users
- Track issue priority and status

### Role Validation
- Only users with **PROJECT_OWNER** role can create issues
- Only users with **ASSIGNEE** role can be assigned issues

### Inter-Service Communication
Services communicate using **Feign Client**.

Example:

@FeignClient(name = "user-service")
public interface UserFeignClient {
    @GetMapping("/api/users/{id}")
    UserResponseDTO getUserById(@PathVariable("id") Integer id);
}

### Exception Handling

#### Custom exceptions are used for better API error handling:
- ResourceNotFoundException
- DuplicateIssueException
- AccessDeniedException

### Data Validation

#### The application performs validation to ensure:
- Issue summary is unique within a project
- Project exists before creating an issue
- Assigned user exists and has correct role

## Future Enhancements

- Implement authentication using Spring Security + JWT
- Add PATCH endpoint for partial updates
- Implement centralized configuration
- Add distributed logging

## Author

Developed as part of a Spring Boot Microservices project to demonstrate modern backend development practices including service discovery, API gateway routing, and inter-service communication.
