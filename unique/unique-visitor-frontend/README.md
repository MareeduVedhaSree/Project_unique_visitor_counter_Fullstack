# unique-visitor-counter
Unique Visitor Counter with HashSet | Spring Boot + React


# 🚀 Unique Visitor Counter

A **full-stack web application** that tracks unique visitors using **HashSet** de-duplication with **O(1) performance**. Built with **Spring Boot** (backend) and **React** (frontend).

---

## 📊 Features

| Feature | Description |
|---------|-------------|
| ✅ **HashSet De-duplication** | Automatically ignores duplicate visitors |
| ✅ **Real-time Analytics** | Live visitor count and statistics |
| ✅ **Dark Mode** | Toggle between light/dark themes |
| ✅ **Visitor Trends** | Interactive chart showing visitor patterns |
| ✅ **Session Tracking** | Track current session visitors |
| ✅ **API Endpoints** | 7 REST APIs for full CRUD operations |
| ✅ **Database Persistence** | MySQL storage for permanent data |

---

## 🛠️ Tech Stack

### Backend
| Technology | Purpose |
|------------|---------|
| **Java 21** | Programming Language |
| **Spring Boot 4.1.0** | Framework |
| **HashSet** | De-duplication Logic |
| **JPA/Hibernate** | ORM |
| **MySQL 8.0** | Database |
| **Maven** | Build Tool |

### Frontend
| Technology | Purpose |
|------------|---------|
| **React 19** | UI Framework |
| **Axios** | HTTP Client |
| **Chart.js** | Data Visualization |
| **Framer Motion** | Animations |
| **React Icons** | Icons |
| **React Toastify** | Notifications |

---

## 📁 Project Structure
unique-visitor-counter/
├── backend/
│ ├── src/main/java/com/uniquevisitor/
│ │ ├── controller/ # REST APIs
│ │ ├── service/ # HashSet Logic
│ │ ├── repository/ # JPA Repository
│ │ ├── entity/ # Database Entity
│ │ └── dto/ # Data Transfer Objects
│ ├── src/main/resources/
│ │ └── application.properties
│ └── pom.xml
│
└── frontend/
├── src/
│ ├── App.js # Main Component
│ ├── App.css # Styling
│ └── index.js # Entry Point
├── public/
│ └── index.html
├── package.json
└── README.md


---

## 🚀 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/visitors/track` | Add new visitor |
| `GET` | `/api/visitors/count` | Get unique count |
| `GET` | `/api/visitors/check/{id}` | Check if visitor exists |
| `POST` | `/api/visitors/reset` | Reset reporting window |
| `GET` | `/api/visitors/all` | Get all visitors |
| `GET` | `/api/visitors/stats` | Get statistics |
| `GET` | `/api/visitors/health` | Health check |

---

## ⚡ Performance

| Operation | Time Complexity |
|-----------|-----------------|
| Add Visitor | **O(1)** |
| Check Duplicate | **O(1)** |
| Get Count | **O(1)** |
| Reset Window | **O(n)** |

---

## 🎯 How It Works

### Core Logic - HashSet

```java
Set<String> uniqueVisitors = ConcurrentHashMap.newKeySet();

public boolean addVisitor(String visitorId) {
    if (uniqueVisitors.contains(visitorId)) {
        return false;  // Duplicate - Ignored!
    }
    uniqueVisitors.add(visitorId);
    return true;  // New Visitor!
}
