# CineBook – AI Powered Movie Ticket Booking Platform

Java Full Stack project: **React (Vite) + Spring Boot 3 (Java 17) + MySQL + JWT**.

```
CineBook/
├── backend/    Spring Boot REST API  (http://localhost:8080)
├── frontend/   React app             (http://localhost:5173)
├── database/   schema.sql + sample-data.sql (optional – the backend creates everything itself)
├── README.md
└── .gitignore
```

## 1. Install once
| Tool | Version |
|---|---|
| JDK | 17 or newer |
| Maven | 3.9+ |
| Node.js | 18 / 20 / 22 |
| MySQL Server + Workbench | 8.x |

VS Code extensions: *Extension Pack for Java*, *Spring Boot Extension Pack*, *ES7+ React snippets*.

## 2. Database
1. Start MySQL (service must be running on port 3306).
2. Open `backend/src/main/resources/application.properties` and set
   `spring.datasource.password=` to **your MySQL root password**.
3. That is all. The database `cinebook` and all tables are created automatically on first start,
   and sample data (admin, 12 movies, 6 theatres, 12 screens with seats, 5 days of shows, 3 coupons) is inserted.

(Optional) To see/create the tables by hand, run `database/schema.sql` in MySQL Workbench.

## 3. Run the backend – Terminal 1
```bash
cd CineBook/backend
mvn spring-boot:run
```
Wait for `CineBook ready. Admin login: admin@cinebook.com / Admin@123`.
Test: open http://localhost:8080/api/movies – you should see JSON.

## 4. Run the frontend – Terminal 2
```bash
cd CineBook/frontend
npm install
npm run dev
```
Open **http://localhost:5173**

## 5. Logins
| Role | Email | Password |
|---|---|---|
| Admin | admin@cinebook.com | Admin@123 |
| User | register a new account on the site | – |

## 6. Try this flow (demo script for interviews)
1. Register a user → pick favourite genres in Profile (feeds the recommendation engine).
2. Home → open a movie → choose date/theatre/time → pick seats.
3. Apply coupon `WELCOME50` → Proceed to payment → choose **Mock payment** → QR ticket.
4. My Bookings → cancel a booking (seat becomes free again).
5. Login as admin → Dashboard shows revenue; add a movie, a show, a coupon.

## 7. REST API summary
Public: `POST /api/auth/register|login`, `GET /api/movies`, `/api/movies/{id}`, `/api/movies/search?q=&language=&genre=`,
`/api/movies/smart-search?q=`, `/api/movies/trending`, `/api/movies/{id}/similar`, `/api/movies/{id}/reviews`,
`GET /api/theatres`, `/api/theatres/cities`, `GET /api/shows?movieId=&city=&date=`, `/api/shows/{id}`, `/api/shows/{id}/seats`, `GET /api/coupons`.

Logged-in (header `Authorization: Bearer <token>`): `GET/PUT /api/users/me`, `PUT /api/users/me/password`,
`GET /api/notifications`, `GET /api/recommendations`, `POST /api/movies/{id}/reviews`,
`POST /api/bookings`, `GET /api/bookings/my`, `GET /api/bookings/{id}`, `PUT /api/bookings/{id}/cancel`,
`POST /api/payments/pay`, `POST /api/coupons/validate`, `GET/POST/DELETE /api/wishlist/{movieId}`.

Admin only (`ROLE_ADMIN`): everything under `/api/admin/**` –
`movies`, `theatres`, `screens`, `shows`, `coupons` (POST/PUT/DELETE), `GET users|bookings|stats`.

### Postman quick test
1. `POST http://localhost:8080/api/auth/login` body (JSON) `{"email":"admin@cinebook.com","password":"Admin@123"}` → copy `token`.
2. `GET http://localhost:8080/api/admin/stats` with *Authorization → Bearer Token* → paste token.
3. Booking: `POST /api/bookings` `{"showId":1,"seatIds":[1,2],"couponCode":"WELCOME50"}` then
   `POST /api/payments/pay` `{"bookingId":1,"method":"MOCK"}`.

## 8. How the key features work
* **Security** – BCrypt passwords, JWT (24h), `JwtAuthFilter` reads the Bearer token, roles `ROLE_USER`/`ROLE_ADMIN`.
* **No double booking** – `booking_seats` has `UNIQUE(show_id, seat_id)`; unpaid bookings hold seats for 10 minutes then expire (scheduled job).
* **Pricing** – seat price = show price × (REGULAR 1, PREMIUM 1.5, VIP 2); coupon discount = % capped by max discount.
* **Payment** – simulated: UPI (validates `name@bank`), Card (16 digits, MM/YY, CVV), Mock (always OK).
* **AI-style features (pure Java, no paid API)** – see `RecommendationService`:
  personalised recommendations (genre/language scores from bookings, wishlist, reviews, profile),
  trending (bookings in last 7 days), smart search (synonyms: "funny" → comedy, weighted fields), similar movies (genre overlap).

## 9. Troubleshooting
| Problem | Fix |
|---|---|
| `Access denied for user 'root'` | wrong password in `application.properties` |
| `Communications link failure` | MySQL is not running |
| Port 8080 busy | change `server.port` and `VITE_API_URL` (copy `frontend/.env.example` to `.env`) |
| Login works but pages show network error | backend not running or CORS origin differs from `http://localhost:5173` |
| Lombok errors in VS Code | install *Extension Pack for Java*, then *Java: Clean Java Language Server Workspace* |

## 10. Upload to GitHub
```bash
cd CineBook
git init
git add .
git commit -m "CineBook - full stack movie booking app"
git branch -M main
git remote add origin https://github.com/<your-username>/CineBook.git
git push -u origin main
```
