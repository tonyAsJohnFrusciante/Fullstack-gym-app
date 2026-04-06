# Gym Booking System

A full-stack web application for managing gym session bookings with role-based access control. Members can book workout sessions, while admins manage schedules, templates, and news updates.

---

## Features

### Member Features
- **Interactive Booking Calendar**
  - Visual calendar with available sessions
  - Book up to 3 sessions per week
  - Maximum 1 session per day
  - Real-time availability updates
  
- **Booking Management**
  - View upcoming bookings
  - View booking history
  - Cancel bookings
  - Inline error messages for booking conflicts

- **News Feed**
  - Read latest gym announcements
  - Chronologically ordered updates

### Admin Features
- **Session Management**
  - View sessions by status (Open/Closed/Completed)
  - Open/Close individual sessions
  - Calendar-based date selection
  - Grouped by date with session details

- **Template Management**
  - Define weekly recurring session templates
  - Add/Remove time slots for specific days
  - Automatic session generation from templates
  - Smart generation for current week

- **All Bookings View**
  - Calendar interface to view bookings by date
  - See all member bookings grouped by day
  - Member details (name, email)

- **News Management**
  - Create, edit, and delete news posts
  - Real-time updates for members

- **Automated Scheduling**
  - Weekly session generation via scheduler
  - Configurable schedule time
  - Template-based session creation

---

## Tech Stack

### Backend
- **Framework:** Spring Boot 4.0.1
- **Language:** Java 21
- **Database:** PostgreSQL 18.1.2
- **Security:** Spring Security + JWT
- **ORM:** JPA/Hibernate
- **Build Tool:** Maven
- **Scheduler:** Spring Scheduler

### Frontend
- **Framework:** React 19.2.4
- **Language:** TypeScript 5.9.3
- **Build Tool:** Vite
- **Routing:** React Router v7
- **HTTP Client:** Axios
- **Styling:** CSS Modules

### Key Libraries & Technologies
- **JWT:** Token-based authentication
- **BCrypt:** Password hashing
- **CORS:** Cross-origin resource sharing
- **Time Zones:** Europe/Athens (UTC+2/+3)

---

### Authentication Flow
1. User logs in with email/password
2. Backend verifies credentials via Spring Security
3. JWT token generated with user email + role
4. Frontend stores token, sends with every request
5. Backend validates token on protected routes

---

## Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 18 or higher
- PostgreSQL 16
- Maven 3.8+
- npm or yarn

