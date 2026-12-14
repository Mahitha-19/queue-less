# QueueLess – Smart Clinic Queue Management System

## 📌 Overview

QueueLess is a web-based clinic queue management system designed to reduce patient waiting time and overcrowding at clinics. It allows patients to book tokens remotely, track their queue position, and receive dynamically updated estimated waiting times without standing in long queues.

Clinic owners can manage patient queues through a dedicated dashboard and control the consultation flow.

## 🎯 Problem Statement

Patients often visit clinics early in the morning and wait for hours to consult doctors. QueueLess addresses this problem by digitizing token booking and providing real-time queue visibility, helping patients arrive closer to their consultation time.

## ✨ Key Features

### 👤 Patient Module
- Secure patient authentication using OTP verification.
- Patient registration and profile management.
- Search and view available clinics.
- Book clinic tokens remotely.
- View token number and current queue position.
- Track dynamically estimated waiting time.

### 🏥 Clinic Owner Module
- Secure owner login using JWT authentication.
- View waiting and currently consulting patients.
- Call the next patient from the queue.
- Complete consultations and automatically update queue positions.
- Manage clinic-specific patient queues.

### ⚡ Smart Queue Management
- Automatic token number generation.
- Dynamic waiting time estimation based on completed consultations.
- Automatic queue position updates.
- Concurrent booking protection to prevent duplicate token numbers.
- Role-based access control for patients and clinic owners.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Backend development |
| Spring Security | Authentication and authorization |
| JWT | Secure token-based authentication |
| MySQL | Database |
| Spring Data JPA & Hibernate | Database operations |
| React.js | Frontend development |
| HTML & CSS | User interface |
| REST APIs | Frontend-backend communication |
| BCrypt | Password encryption |

## 🔄 Application Workflow

1. Patients request an OTP and verify their mobile number.
2. New patients complete their profile, while existing patients authenticate.
3. Patients search for clinics and book available tokens.
4. The system generates a token number and calculates the estimated waiting time.
5. Patients monitor their queue position from home.
6. Clinic owners view the waiting queue through their dashboard.
7. Owners call the next patient and mark consultations as completed.
8. The system updates queue positions and recalculates estimated waiting times.

## ⏱️ Dynamic Waiting Time Calculation

Unlike systems that use a fixed waiting time for every patient, QueueLess uses actual consultation durations to improve waiting time estimates.

- Records completed consultation durations.
- Calculates the average consultation time.
- Uses the remaining patients ahead in the queue to estimate waiting time.
- Updates estimates as consultations are completed.

**Estimated Waiting Time = Average Consultation Duration × Patients Ahead**

This provides more realistic waiting time estimates as the queue progresses.

## 🔐 Security Implementation

- JWT-based authentication.
- Spring Security for endpoint protection.
- BCrypt password hashing.
- Role-based authorization for patients and clinic owners.
- OTP verification for patient authentication.
- Clinic ownership validation for owner-specific queue operations.

## 🏗️ Project Architecture

The application follows a layered backend architecture:

- **Controller Layer:** Handles incoming REST API requests.
- **Service Layer:** Implements business logic and queue management.
- **Repository Layer:** Handles database interactions using Spring Data JPA.
- **Entity Layer:** Represents database entities.
- **DTO Layer:** Transfers data securely between application layers.

## 🗄️ Database

MySQL is used to maintain:

- Patient details
- Clinic information
- Clinic owner details
- Token and queue records
- Consultation status and history

## 🚀 Future Enhancements

- Real-time queue updates using WebSockets.
- SMS-based OTP delivery.
- Patient notifications for upcoming consultations.
- Improved waiting time prediction using historical consultation data.
- Cloud deployment for public accessibility.

## 💡 Project Outcome

QueueLess aims to make clinic visits more convenient by reducing unnecessary waiting, improving queue transparency, and helping clinics manage patient flow efficiently.


**Project Name:** QueueLess – Smart Clinic Queue Management System  
**Developed using:** Java, Spring Boot, React.js and MySQL  
**Project Type:** Full-Stack Web Application
