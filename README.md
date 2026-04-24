# 📌 Area Insider

**Area Insider** is a location-based platform that enables users to explore, review, and report issues in different areas. It combines community-driven insights with real-time complaint tracking and housing listings.

---

## 🚀 Features

### 👤 Authentication & User Management

* JWT-based authentication (Login/Register)
* Profile management & update
* Change password functionality
* Role management (USER / STAFF / ADMIN)

---

### 📍 Area Management

* Browse all areas with pagination
* Search areas by keyword
* View top-rated areas
* Admin can create/update/delete areas

---

### ⭐ Reviews System

* Create, update, delete reviews
* Upvote / Downvote reviews
* Filter reviews by:

  * Area
  * Category (Infrastructure, Safety, etc.)
* Get top reviews per area
* Pagination support

---

### 🚨 Complaint System

* Report complaints for an area
* Track complaint status:

  * OPEN → IN_PROGRESS → RESOLVED → CLOSED
* Upvote complaints
* Filter by:

  * Status
  * Category (Road, Water, Garbage, etc.)
* Admin can update complaint status

---

### 💬 Comment System

* Add comments to:

  * Reviews
  * Complaints
  * Listings
* Nested interaction support
* Pagination + recent comments API

---

### 🏠 Housing Listings

* Create property listings (Rent / Sale / PG / etc.)
* Filter listings by:

  * Area
  * Price range
  * Property type
* Toggle listing availability
* View recent listings

---

### 📸 File Upload (AWS S3)

* Upload:

  * Review images
  * Complaint images
  * Listing images
  * Profile image
* Delete images from storage

---

## 🛠️ Tech Stack

### Backend

* Java 21
* Spring Boot 3
* Spring Security (JWT Authentication)
* Spring Data JPA

### Database

* MySQL

### Cloud / Storage

* AWS S3 (Image storage)

---

## 🔐 Security

* JWT-based stateless authentication
* Role-based authorization (USER / STAFF / ADMIN)
* Protected endpoints using Bearer Token

---

## 📡 API Overview

### Base URLs

```
http://localhost:8080
https://api.areainsider.com
```

---

### 🔑 Authentication APIs

* `POST /api/auth/register` → Register user
* `POST /api/auth/login` → Login (returns JWT)
* `GET /api/auth/validate` → Validate token

---

### 📍 Area APIs

* `GET /api/areas` → Get all areas
* `POST /api/areas` → Create area (Admin)
* `GET /api/areas/search` → Search areas
* `GET /api/areas/top-rated` → Top areas

---

### ⭐ Review APIs

* `POST /api/reviews` → Create review
* `GET /api/reviews/area/{areaId}` → Reviews by area
* `POST /api/reviews/{reviewId}/upvote`
* `POST /api/reviews/{reviewId}/downvote`

---

### 🚨 Complaint APIs

* `POST /api/complaints` → Create complaint
* `GET /api/complaints/area/{areaId}`
* `PATCH /api/complaints/{complaintId}/status` (Admin)

---

### 🏠 Listing APIs

* `POST /api/listings` → Create listing
* `GET /api/listings/area/{areaId}`
* `PATCH /api/listings/{listingId}/availability`

---

### 💬 Comment APIs

* `POST /api/comments` → Add comment
* `GET /api/comments/{parentType}/{parentId}`

---

### 📸 Upload APIs

* `POST /api/uploads/image`
* `POST /api/uploads/review-images`
* `DELETE /api/uploads/images`

---

## ⚙️ Setup Instructions

### 1️⃣ Clone Repository

```bash
git clone https://github.com/mahammadalfazArea-insider-backend.git
cd area-insider
```

---

### 2️⃣ Configure Database

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/areainsider
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

### 3️⃣ Configure AWS S3

Add your credentials:

```properties
aws.accessKey=YOUR_KEY
aws.secretKey=YOUR_SECRET
aws.bucketName=YOUR_BUCKET
```

---

### 4️⃣ Run the Application

```bash
mvn spring-boot:run
```

---

## 🧠 Architecture Highlights

* Layered Architecture (Controller → Service → Repository)
* DTO-based API design
* Pagination support across modules
* Modular feature separation:

  * Reviews
  * Complaints
  * Listings
  * Comments

---

## 📈 Future Enhancements

* Real-time notifications
* Geo-location based filtering
* AI-based area insights
* Mobile app integration

---

## 👨‍💻 Author

**Mahammad Alfaz**

* GitHub: https://github.com/MahammadAlfaz
* LinkedIn: https://www.linkedin.com/in/mahammad-alfaz-b27b3225a

---
