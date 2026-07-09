\# NoteNest



NoteNest is a collaborative note-taking web application built with Spring Boot.



It allows users to create personal notes, manage checklists, create groups, and share notes with other users.



\## Features



\- User registration and login

\- Secure authentication with Spring Security

\- Personal note management

\- Checklist creation and tracking

\- Group creation

\- Group-based note sharing

\- Group invitation system

\- Forgot password and reset password flow

\- Email support with Gmail SMTP

\- MySQL database integration

\- Actuator and Prometheus monitoring support



\## Tech Stack



\- Java 17

\- Spring Boot

\- Spring Security

\- Spring Data JPA

\- Thymeleaf

\- MySQL

\- Maven

\- HTML

\- CSS

\- JavaScript

\- AWS EC2

\- Nginx



\## Project Structure



```text

src/main/java/com/notenest

├── config        # Security configuration

├── controller    # Request handling layer

├── model         # Entity classes

├── repository    # Database access layer

├── service       # Business logic layer

└── NotenestApplication.java

```



```text

src/main/resources

├── static        # CSS and JavaScript files

├── templates     # Thymeleaf HTML pages

└── application.properties

```



\## Configuration



Sensitive values are managed with environment variables.



Example:



```properties

DB\_URL=jdbc:mysql://localhost:3306/notenestdb

DB\_USERNAME=root

DB\_PASSWORD=your\_db\_password

MAIL\_USERNAME=your\_email@example.com

MAIL\_PASSWORD=your\_mail\_app\_password

```



\## How to Run Locally



Clone the repository:



```bash

git clone https://github.com/ibrahimyuruk/notenest.git

```



Go to the project directory:



```bash

cd notenest

```



Create a MySQL database:



```sql

CREATE DATABASE notenestdb;

```



Run the project:



```bash

./mvnw spring-boot:run

```



On Windows:



```cmd

mvnw.cmd spring-boot:run

```



Open in browser:



```text

http://localhost:8080

```



\## Deployment



This project was deployed on an AWS EC2 Ubuntu server using:



\- Java runtime

\- MySQL

\- Nginx reverse proxy

\- Systemd service

\- HTTPS configuration

\- Prometheus and Grafana monitoring setup



\## Purpose



This project was developed as a full-stack web application demo to practice backend development, authentication, database integration, deployment, and DevOps fundamentals.



\## Author



\*\*Halil İbrahim Yürük\*\*  

Computer Engineering Student  

GitHub: \[@ibrahimyuruk](https://github.com/ibrahimyuruk)

