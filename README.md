# 🛒 E-Commerce API

A robust, scalable, and secure RESTful API for an E-Commerce platform. Built with modern backend technologies, this project provides a solid foundation for managing users, products, orders, and authentication with high performance and reliability.

## 🚀 Tech Stack

- **Core**: Java 25, Spring Boot 3.5.10
- **Security**: JWT (JSON Web Tokens), Spring Security
- **Database**: MySQL, Spring Data JPA
- **API Documentation**: Swagger / OpenAPI 3

## ✨ Key Features

- **Advanced Authentication**: Secure JWT-based authentication and role-based authorization.
- **Optimized Data Retrieval**: Efficient pagination and sorting for large datasets (e.g., products, orders).
- **Data Integrity**: Enforced ACID transactions across critical business operations using `@Transactional`.
- **API Documentation**: Interactive Swagger UI for easy API exploration and testing.
- **Containerization**: Fully Dockerized for seamless deployment.

## 🐳 Quick Start

The easiest way to run the application is using Docker Compose. This will spin up both the MySQL database and the Spring Boot application container.

### Prerequisites
- Docker & Docker Compose installed on your machine.

### Run the Application

1. Clone the repository and navigate to the project directory.
2. Build and start the containers:
   ```bash
   docker-compose up -d --build
   ```
3. The API will be accessible at: `http://localhost:8080`
4. Access Swagger UI Documentation at: `http://localhost:8080/swagger-ui/index.html`

### Stopping the Application
```bash
docker-compose down
```

## 🛠 Project Structure Overview
- `src/main/java`: Source files separated into controllers, services, repositories, models, and security config.
- `Dockerfile` & `docker-compose.yml`: Automated container setup containing the Spring application and MySQL database.
