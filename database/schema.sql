-- Reference schema. Hibernate creates and updates these tables automatically.
CREATE DATABASE IF NOT EXISTS auth_db; CREATE DATABASE IF NOT EXISTS department_db;
CREATE DATABASE IF NOT EXISTS employee_db; CREATE DATABASE IF NOT EXISTS attendance_db;
CREATE DATABASE IF NOT EXISTS leave_db; CREATE DATABASE IF NOT EXISTS payroll_db;
CREATE DATABASE IF NOT EXISTS notification_db;

CREATE TABLE IF NOT EXISTS auth_db.users (id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, role VARCHAR(255) NOT NULL);
CREATE TABLE IF NOT EXISTS department_db.department (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) UNIQUE);
CREATE TABLE IF NOT EXISTS employee_db.employee (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255),
  email VARCHAR(255) UNIQUE, department_id BIGINT NOT NULL, designation VARCHAR(255), basic_salary DECIMAL(38,2) NOT NULL);
CREATE TABLE IF NOT EXISTS attendance_db.attendance (id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255), date DATE, UNIQUE (email, date));
CREATE TABLE IF NOT EXISTS leave_db.leave_request (id BIGINT AUTO_INCREMENT PRIMARY KEY, email VARCHAR(255),
  start_date DATE, end_date DATE, reason VARCHAR(255), status VARCHAR(255), decided_by VARCHAR(255));
CREATE TABLE IF NOT EXISTS payroll_db.payslip (id BIGINT AUTO_INCREMENT PRIMARY KEY, email VARCHAR(255), name VARCHAR(255),
  pay_month VARCHAR(255), working_days INT NOT NULL, paid_days INT NOT NULL,
  basic_salary DECIMAL(38,2), net_salary DECIMAL(38,2), UNIQUE (email, pay_month));
CREATE TABLE IF NOT EXISTS notification_db.notification (id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255), message VARCHAR(255));
