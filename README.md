# ShopKart: E-commerce Web Application

A full stack shopping app: a **Spring Boot REST API** with **JWT login** and **USER / ADMIN roles**, a **MySQL** database, and a **React** front end.

[![CI](https://github.com/Vineetsing9019/ShopKart/actions/workflows/ci.yml/badge.svg)](https://github.com/Vineetsing9019/ShopKart/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white)
![React](https://img.shields.io/badge/React-19-20232A?logo=react&logoColor=61DAFB)
![Docker](https://img.shields.io/badge/Docker_Compose-2496ED?logo=docker&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)

<p>
  <img src="docs/screenshots/home-desktop.png" alt="ShopKart home page with the product list" width="68%">
  <img src="docs/screenshots/home-phone.png" alt="ShopKart home page on a phone" width="22%">
</p>

| Cart (USER) | Add product (ADMIN) | Swagger UI |
|---|---|---|
| ![Cart page](docs/screenshots/cart-desktop.png) | ![Admin add product page](docs/screenshots/admin-add-product-desktop.png) | ![Swagger UI](docs/screenshots/swagger-ui.png) |

More screenshots: [login](docs/screenshots/login-desktop.png), [product details](docs/screenshots/product-details-desktop.png).

## Live demo

**Try it: https://vineetsing9019.github.io/ShopKart/** (React front end on GitHub Pages, API on Render)

| Login | Email | Password |
|---|---|---|
| User | demo@shopkart.com | demo@123 |
| Admin | admin@shopkart.com | admin@123 |

The API runs on Render's free plan, so the first request after a quiet spell can take up to a minute. The online demo uses the `demo` Spring profile: an in-memory H2 database filled with sample products on every start (`DemoData.java`), so it needs no MySQL server and resets itself.

## Features

- Register and log in; the server returns a **JWT** that the React app sends with every request.
- **Roles:** an ADMIN adds, updates and deletes products and can list users; a USER manages their own cart.
- Clear security answers: **401** when the token is missing, wrong or expired, **403** when the role is not allowed.
- Product list (paged), **search** by category, name and highest price, **sort by price**, product details page.
- Cart: add items, see your cart with the bill total, remove items.
- Passwords stored with **BCrypt** and never sent back by the API; sign-up input checked with a DTO and `@Valid`.
- **Swagger UI** (OpenAPI 3) with an Authorize button for the JWT.
- **32 automated tests** (unit + integration) that run on every push in **GitHub Actions**.
- **Docker Compose** file that starts MySQL, the API and the front end together.
- **Postman collection** with test scripts for every main API.

## Production-ready parts

| Part | What it does |
|---|---|
| Flyway migrations | The tables are made from SQL files in `backend/src/main/resources/db/migration` (V1 baseline, V2 indexes). Hibernate only checks them (`ddl-auto=validate`). |
| Health check | `GET /actuator/health` shows if the app and the database are up. |
| Request id in logs | Every request gets an id (`X-Request-Id` header) that is printed on each log line, so one request can be traced. |
| Security headers | HSTS, `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` and `Referrer-Policy` on every reply. |
| Paging and sorting | `GET /search-products?page=0&size=9&sortBy=price&sort=ASC` returns one page (`content`, `totalPages`, ...). Without `page` it returns the whole list. |
| Indexes | On `product.category`, `product.price` and `product.name`, the columns the search uses. |
| Cache | The category list is kept in memory with Caffeine and cleared when a product changes. |
| Speed | gzip for JSON, `open-in-view=false`, a small HikariCP pool, lazy-loaded React pages. Lighthouse (mobile): performance 97, accessibility 100. |
| CI and Dependabot | GitHub Actions runs the tests and builds on every push; Dependabot checks Maven, npm and Actions versions every week. |

## Tech stack

| Part | Built with |
|---|---|
| Backend | Java 17, Spring Boot 4, Spring MVC, Spring Data JPA (Hibernate), Spring Data REST, Spring Security, JWT (jjwt), Bean Validation, Maven |
| Database | MySQL (H2 in memory for the demo and the tests) |
| Frontend | React 19, React Router, React Hook Form, Bootstrap 5, Vite |
| API docs | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito, Spring MockMvc, AssertJ, Postman |
| DevOps | GitHub Actions (CI + GitHub Pages), Docker, Docker Compose, Render |

## Architecture

```mermaid
flowchart LR
    U([Browser]) --> R[React app<br/>Vite + Bootstrap]
    R -- "REST + JSON, Bearer JWT" --> F

    subgraph API [Spring Boot API]
        direction LR
        F[Spring Security<br/>JwtTokenFilter + role rules] --> C[Controllers<br/>UserController, ProductController<br/>+ Spring Data REST]
        C --> S[Services<br/>UserService, ProductService]
        S --> P[Repositories<br/>Spring Data JPA]
    end

    P --> D[(MySQL)]
```

1. The user logs in; `UserController` checks the password with Spring Security and `JwtTokenUtil` returns a signed JWT (user id, email, roles).
2. The React app keeps the token and sends it in the `Authorization` header.
3. `JwtTokenFilter` reads the token on every request and sets the logged-in user; `SecurityConfiguration` decides which role may call which API.
4. Controllers call services, services call JPA repositories, and Hibernate talks to MySQL.

## Main APIs

Full, clickable list: **Swagger UI** at http://localhost:8080/swagger-ui.html once the backend is running (OpenAPI JSON at `/v3/api-docs`). Log in with `POST /users/login`, copy `jwtToken`, click **Authorize** and paste it.

| Method | Endpoint | Who |
|---|---|---|
| POST | `/users/register` | anyone |
| POST | `/users/login` (returns JWT) | anyone |
| GET | `/products`, `/products/{id}` | anyone |
| GET | `/categories`, `/search-products?category=&name=&maxPrice=&sort=ASC` | anyone |
| POST / PUT / DELETE | `/products` | ADMIN |
| GET | `/users` | ADMIN |
| POST / PUT / DELETE | `/carts` | USER |

## How to run

### Option 1: on your PC

You need Java 17+, Node 22 and MySQL. No Maven install is needed: the project has the Maven wrapper.

**1. Database**

```sql
CREATE DATABASE shopkart;
```

**2. Backend** (port 8080). Give your MySQL password as an environment variable, not in a file you commit:

```bash
cd backend
set DB_PASSWORD=your_mysql_password      # Windows (Linux/Mac: export DB_PASSWORD=...)
mvnw spring-boot:run                     # Linux/Mac: ./mvnw spring-boot:run
```

Tables are created automatically (`ddl-auto=update`). To try it without MySQL, run the demo profile instead: `mvnw spring-boot:run -Dspring-boot.run.profiles=demo` (H2 in memory, sample products, the two logins above).

**3. Frontend** (port 5173)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The API address comes from `frontend/.env` (`VITE_API_URL=http://localhost:8080`).

### Option 2: Docker Compose

```bash
cp .env.example .env        # then set the passwords and a JWT_SECRET (openssl rand -base64 32)
docker compose up --build
```

| What | Address |
|---|---|
| Front end | http://localhost:3000/ShopKart/ |
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| MySQL | localhost:3307 |

All passwords and the JWT key are read from `.env`, which git ignores. On every push, CI builds these images, starts the stack and checks that register, login and the front end work.

## Tests

```bash
cd backend
mvnw test          # Linux/Mac: ./mvnw test
```

The tests use an in-memory H2 database (profile `test`), so they need no MySQL.

| Test class | What it checks |
|---|---|
| `UserServiceTest` (Mockito) | sign-up saves a BCrypt password, always gives ROLE_USER (roles sent by the client are ignored), a used email is refused |
| `ProductServiceTest` (Mockito) | search with no sort, price low to high, price high to low |
| `MyUserDetailsServiceTest` (Mockito) | the user is loaded with roles as authorities, an unknown email is refused |
| `JwtTokenUtilTest` | a new token is valid and carries the email and id; a token signed with another key, a changed token and garbage are refused |
| `ApiSecurityIntegrationTest` (`@SpringBootTest` + MockMvc) | register and login, search filters, 401 without a token or with a fake one, 403 for a USER on admin APIs, ADMIN adds and deletes products, USER adds to cart, no password in user replies, Swagger docs are public |

GitHub Actions (`.github/workflows/ci.yml`) runs the backend tests, builds the front end, and builds and starts the Docker Compose stack on every push.

### Postman

`docs/postman/ShopKart.postman_collection.json` has 20 requests in order (register, login, catalogue, admin product add / update / delete, cart, and the 401 / 403 checks), each with test scripts. The login requests save `{{token}}` and `{{adminToken}}` for the requests after them. Import it into Postman, or run it from the command line against the demo profile:

```bash
postman collection run docs/postman/ShopKart.postman_collection.json --env-var "baseUrl=http://localhost:8080"
```

## Project structure

```
ShopKart/
├── backend/                          Spring Boot REST API
│   ├── src/main/java/com/itvedant/shopkart/
│   │   ├── controllers/              UserController (register, login), ProductController (categories, search)
│   │   ├── services/                 UserService, ProductService, MyUserDetailsService
│   │   ├── repositories/             Product, User, Cart (Spring Data JPA + Spring Data REST)
│   │   ├── models/                   entities, DTOs, projections, ProductSpecification
│   │   ├── SecurityConfiguration.java        which role can call which API, 401 / 403
│   │   ├── JwtTokenUtil.java, JwtTokenFilter.java   create and check tokens
│   │   ├── OpenApiConfig.java        Swagger UI title and the JWT Authorize button
│   │   └── DemoData.java             sample data for the demo profile
│   ├── src/main/resources/           application.properties (MySQL), application-demo.properties (H2)
│   ├── src/test/                     unit and integration tests, application-test.properties
│   └── Dockerfile
├── frontend/                         React app (Vite)
│   ├── src/                          Home, Product, Details, Login, Register,
│   │                                 MyCart, CartList, AddProduct, UpdateProduct
│   └── Dockerfile, nginx.conf        production build served by nginx
├── docs/
│   ├── postman/                      Postman collection
│   └── screenshots/
├── .github/workflows/                ci.yml (build, tests, Docker), pages.yml (front end to GitHub Pages)
├── docker-compose.yml, .env.example
└── render.yaml                       Render blueprint for the online demo API
```

## What I learned

- Layering a Spring Boot app: Controller → Service → Repository.
- Securing APIs with Spring Security, a custom JWT filter and role rules, and returning the right status (401 or 403).
- JPA relationships (`@OneToMany`, `@ManyToOne`), projections, Specifications and `@Query`.
- Testing: unit tests with Mockito, full API tests with MockMvc on an H2 database.
- Calling a secured REST API from React and keeping the token after login.
- Packaging with Docker and running checks automatically with GitHub Actions.

## License

[MIT](LICENSE)

---

Built by **Vineetsing Girase** during the Java Full Stack course at I.T. Vedant, Mumbai.
[GitHub](https://github.com/Vineetsing9019) · [LinkedIn](https://www.linkedin.com/in/vineetsing-girase) · [Portfolio](https://vineetsing9019.github.io/portfolio/)
