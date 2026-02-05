E-commerce Project
Dự án thương mại điện tử được xây dựng bằng Spring Boot và MySQL.


Yêu cầu hệ thống
Java 17 hoặc cao hơn
Maven 3.6+
MySQL 8.0+
IntelliJ IDEA hoặc IDE tương tự

Cài đặt
Clone repository:
git clone https://gitlab.com/khanhpm1qaz-group/assignment_1_e-commerce_project.git
cd assignment_1_e-commerce_project

Tạo database MySQL:
CREATE DATABASE ecommerce_db;

Cấu hình database:
Tạo/chỉnh sửa file src/main/resources/application.properties:
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

Build project:
mvn clean install //   ./mvnw clean install

Chạy ứng dụng:
mvn spring-boot:run // ./mvnw spring-boot:run

Công nghệ sử dụng
Backend: Spring Boot
Database: MySQL
Build Tool: Maven
ORM: Hibernate/JPA