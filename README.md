# ShopKart: E-commerce Web Application

A full stack shopping app: a **Spring Boot REST API** with **JWT login** and **USER / ADMIN roles**, a **MySQL** database, and a **React** front end.

[![CI](https://github.com/Vineetsing9019/ShopKart/actions/workflows/ci.yml/badge.svg)](https://github.com/Vineetsing9019/ShopKart/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white)
![React](https://img.shields.io/badge/React-19-20232A?logo=react&logoColor=61DAFB)
![Bootstrap](https://img.shields.io/badge/Bootstrap-5-7952B3?logo=bootstrap&logoColor=white)

## Live demo

**Try it: https://vineetsing9019.github.io/ShopKart/** (React front end on GitHub Pages, API on Render)

| Login | Email | Password |
|---|---|---|
| User | demo@shopkart.com | demo@123 |
| Admin | admin@shopkart.com | admin@123 |

The API runs on Render's free plan, so the first request after a quiet spell can take up to a minute. The online demo uses the `demo` Spring profile: an in-memory H2 database filled with sample products on every start (`DemoData.java`), so it needs no MySQL server and resets itself.

## Features

- Register and log in; the server returns a **JWT** that the React app sends with every request.
- **Roles:** an ADMIN adds, updates and deletes products; a USER manages their own cart.
- Product list, **search** and **categories**; product details page.
- Cart: add items, see your cart, remove items.
- Passwords stored with **BCrypt**; input checked with DTOs and `@Valid`.

## Tech stack

| Part | Built with |
|---|---|
| Backend | Java 17, Spring Boot, Spring MVC, Spring Data JPA (Hibernate), Spring Data REST, Spring Security, JWT (jjwt), Bean Validation, Maven |
| Database | MySQL |
| Frontend | React 19, React Router, React Hook Form, Bootstrap 5, Vite |
| Testing | Postman |

## Project structure

```
ShopKart/
├── backend/                     Spring Boot REST API
│   └── src/main/java/com/itvedant/shopkart/
│       ├── controllers/         ProductController, UserController
│       ├── services/            ProductService, UserService, MyUserDetailsService
│       ├── repositories/        Product, User, Cart (JPA)
│       ├── models/              Entities, DTOs, projections, ProductSpecification
│       ├── SecurityConfiguration.java   which role can call which API
│       ├── JwtTokenUtil.java / JwtTokenFilter.java   create and check tokens
│       └── CorsConfig.java
└── frontend/                    React app (Vite)
    └── src/                     Home, Product, Details, Login, Register,
                                 MyCart, CartList, AddProduct, UpdateProduct
```

## Main APIs

| Method | Endpoint | Who |
|---|---|---|
| POST | `/users/register` | anyone |
| POST | `/users/login` (returns JWT) | anyone |
| GET | `/products`, `/products/{id}` | anyone |
| GET | `/categories`, `/search-products` | anyone |
| POST / PUT / DELETE | `/products` | ADMIN |
| GET | `/users` | ADMIN |
| POST / PUT / DELETE | `/carts` | USER |

## Run it locally

**1. Database**

```sql
CREATE DATABASE shopkart;
```

**2. Backend** (port 8080). Set your MySQL password in `backend/src/main/resources/application.properties`, or as an environment variable:

```bash
cd backend
set DB_PASSWORD=your_mysql_password      # Windows (Linux/Mac: export DB_PASSWORD=...)
mvnw spring-boot:run
```

Tables are created automatically (`ddl-auto=update`).

**3. Frontend** (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

## What I learned

- Layering a Spring Boot app: Controller → Service → Repository.
- Securing APIs with Spring Security, a custom JWT filter and role rules.
- JPA relationships (`@OneToMany`, `@ManyToOne`), projections, Specifications and `@Query`.
- Calling a secured REST API from React and keeping the token after login.

---

Built by **Vineetsing Girase** during the Java Full Stack course at I.T. Vedant, Mumbai.
[GitHub](https://github.com/Vineetsing9019) · [LinkedIn](https://www.linkedin.com/in/vineetsing-girase) · [Portfolio](https://vineetsing9019.github.io/portfolio/)
