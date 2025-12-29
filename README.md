# Sales Savvy – E-Commerce Backend

A high-performance and modular **E-commerce backend system** built using **Java** and **Spring Boot**. 
This project follows a Service-Oriented Architecture (SOA) to handle the complete lifecycle of online shopping — from user authentication to secure payment processing.

---

## Features

- **Service-Oriented Architecture**: Decoupled modules for Auth, User, Product, Cart, Order, and Payment.
- **Stateless Authentication**: Secure login using **JWT (JSON Web Tokens)** and Spring Security.
- **Role-Based Access Control (RBAC)**: Distinct permissions for Admin and Customer roles.
- **Payment Gateway Integration**: End-to-end secure transactions via **Razorpay API**.
- **Data Persistence**: Robust database management using **MySQL** and **Spring Data JPA**.
- **Containerization**: Fully Dockerized services for consistent deployment.
- **Data Validation**: Strict request handling using JSR-303 annotations.

---

## Tech Stack

- **Backend**: Java (17+), Spring Boot 3.x, Spring Security <br>
- **Database**: MySQL, Hibernate (ORM) <br>
- **DevOps**: Docker, Maven <br>
- **Testing**: Postman API Testing <br>
- **Version Control**: Git + GitHub 

---

## Project Structure

```text
src/main/java/com/example/demo/
├─ config/        # Security and Application configurations
├─ controllers/   # REST API Endpoints
├─ dto/           # Data Transfer Objects for request/response
├─ entities/      # Database models (JPA Entities)
├─ filter/        # JWT Authentication filters
├─ repositories/  # Database communication layer (JPA)
├─ services/      # Core Business Logic
└─ SalesSavvyBackendApplication.java
```

---

## How to Run Locally

1. **Clone the repository**
   ```bash
   git clone [https://github.com/najilmp/sales-savvy-backend.git](https://github.com/najilmp/sales-savvy-backend.git)
   cd sales-savvy-backend
   ```
2. **Database Setup**
    - Create a MySQL database named ```sales_savvy```.
    - Update ```application.properties``` with your MySQL ```username``` and ```password```.
3. **Configure API Keys**
    - Add your Razorpay ```Key_ID``` and ```Secret``` in the payment service configuration.
4. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
5. **(Optional) Run with Docker**
   ```bash
   docker-compose up --build
   ```
   
---

## Learning Highlights
  -  Mastered Service-Oriented Architecture (SOA) for better separation of concerns.
  -  Implemented professional-grade security using Spring Security and JWT.
  -  Gained hands-on experience in Third-party API integration (Razorpay).
  -  Applied Object-Relational Mapping (ORM) concepts with Hibernate.
  -  Learned to manage multi-service environments using Docker and Docker Compose.

---

## Future Enhancements
  -  Implement an API Gateway for centralized request routing.
  -  Add Email Notifications for order confirmations using Spring Mail.
  -  Introduce Redis Caching to improve product catalog performance.
  -  Implement Microservices communication using Feign Clients or Kafka.

---

## Author
Najil Noushad
