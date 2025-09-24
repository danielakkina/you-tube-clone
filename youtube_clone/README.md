

```
# 🎬 YouTube Clone (Spring Boot + Thymeleaf)

A simple YouTube Clone built with **Spring Boot, JPA/Hibernate, Thymeleaf, and MySQL/PostgreSQL**.  
This project supports **video upload, streaming, likes/dislikes, subscriptions, view tracking, and nested comments**.

---

## 🚀 Features
- ✅ Upload videos with title, description, category & thumbnail.
- ✅ Stream videos and display thumbnails.
- ✅ Track unique views per user (or increment views for anonymous users).
- ✅ Like / Dislike videos.
- ✅ Subscribe & Unsubscribe to channels (users).
- ✅ Delete video (only by uploader).
- ✅ User watch history.
- ✅ Nested Comments (Reply, Edit, Delete).

---


---

## ⚙️ Tech Stack
- **Backend**: Java 17, Spring Boot, Spring Security, JPA/Hibernate
- **Frontend**: Thymeleaf + HTML/CSS + Bootstrap/FontAwesome
- **Database**: MySQL/PostgreSQL
- **Build Tool**: Maven/Gradle

---

## 🖥️ Endpoints Overview

### 🎥 VideoController
- `GET /upload` → Show upload form
- `POST /uploads` → Upload video
- `GET /videos/view/{id}` → Get video thumbnail
- `GET /view/{id}` → Stream video
- `GET /video/{id}` → Video detail page
- `POST /video/{id}/delete` → Delete video
- `POST /videos/{videoId}/like` → Like video
- `POST /videos/{videoId}/dislike` → Dislike video
- `POST /videos/{videoId}/subscribe` → Subscribe to uploader
- `POST /videos/{videoId}/unsubscribe` → Unsubscribe uploader
- `GET /user/history` → View user watch history

### 💬 CommentController
- `POST /video/{videoId}/comments` → Add new comment
- `POST /video/{videoId}/comments/{parentId}/reply` → Reply to comment
- `GET /video/{videoId}/comments/{commentId}/edit` → Edit comment form
- `POST /video/{videoId}/comments/{commentId}/update` → Update comment
- `GET /video/{videoId}/comments/{commentId}/delete` → Delete comment

---

## ▶️ How to Run

### 1. Clone the repo
```bash
git clone https://github.com/<your-username>/youtube-clone.git
cd youtube-clone
````

### 2. Configure Database

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/youtube_clone
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
```

### 3. Run the project

```bash
mvn spring-boot:run
```

Server will start at 👉 `http://localhost:8080`

---

## 👨‍💻 Author

Built with ❤️ by **A Daniel Praveen Kumar**

````
