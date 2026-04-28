# E-Knjižnica

Web aplikacija koja simulira digitalnu knjižnicu. Omogućuje pregled, unos, uređivanje i brisanje knjiga te upload i preuzimanje PDF datoteka.

## Tehnologije

- **Backend:** Spring Boot 3.4, Spring Data JPA, H2 Database, Lombok, SpringDoc OpenAPI
- **Frontend:** Angular 19, PrimeNG, TypeScript
- **Infrastruktura:** Docker, Docker Compose, Nginx

## Pokretanje

### Docker Compose (preporučeno)

```bash
cd backend
mvn package -DskipTests
cd ..
docker compose up --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### Lokalno (development)

**Backend:**
```bash
cd backend
mvn spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm start
```

- Frontend: http://localhost:4200
- Backend: http://localhost:8080

## API Endpointi

| Metoda | Endpoint | Opis |
|--------|----------|------|
| GET | /api/books | Lista svih knjiga |
| GET | /api/books/{id} | Detalji knjige |
| GET | /api/books/search?query= | Pretraga po naslovu/autoru |
| POST | /api/books | Kreiranje knjige (multipart) |
| PUT | /api/books/{id} | Ažuriranje knjige (multipart) |
| DELETE | /api/books/{id} | Brisanje knjige |
| GET | /api/books/{id}/pdf | Download PDF-a |

## Arhitektura

```
Angular (PrimeNG) → Nginx → Spring Boot REST API → JPA/Hibernate → H2 Database
```

- **Controller** → prima HTTP, validira, vraća DTO
- **Service** → poslovna logika
- **Repository** → Spring Data JPA (auto-generiran)
- **Entity** → JPA mapiranje na bazu

## Značajke

- CRUD operacije s validacijom (@NotBlank, PDF content type check)
- PDF upload/download s BLOB storage i lazy loading
- Pretraga po naslovu i autoru (case-insensitive)
- ISBN unique constraint
- Filename sanitizacija (header injection zaštita)
- Error handling s pravilnim HTTP statusima (400, 404, 204)
- Swagger/OpenAPI dokumentacija
- 22 integracijska testa (MockMvc + H2 in-memory)
- Docker multi-stage build za frontend

## Testovi

```bash
cd backend
mvn test
```

## Struktura projekta

```
e-knjiznica/
├── docker-compose.yml
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/example/eknjiznica/
│       ├── entity/Book.java
│       ├── repository/BookRepository.java
│       ├── service/BookService.java
│       ├── controller/BookController.java
│       └── exception/
│           ├── BookNotFoundException.java
│           └── GlobalExceptionHandler.java
└── frontend/
    ├── package.json
    ├── Dockerfile
    ├── nginx.conf
    └── src/app/
        ├── models/book.model.ts
        ├── services/book.service.ts
        └── components/
            ├── book-list/
            └── book-form/
```
