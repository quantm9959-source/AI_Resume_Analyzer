# AI Resume Analyzer

AI Resume Analyzer is a product-style resume analysis platform for candidates and administrators. Candidates can create an account, upload a resume, receive structured analysis, track analysis history, and buy additional analysis credits through a mock purchase flow. Admins can monitor users, analyses, purchases, credit balances, statistics, and export analysis data.

This project is a modern rewrite of an older Streamlit prototype. The current version uses a multi-service architecture with a React frontend, Spring Boot backend, MySQL database, and Python FastAPI AI service.

## Features

### Candidate

- Register and sign in with email/password.
- Continue with Google in demo mode.
- Receive 2 free resume analysis credits on registration.
- Upload a PDF resume for analysis.
- View extracted resume information, predicted field, candidate level, skills, recommended skills, recommended courses, and resume score.
- View previous analysis history.
- Buy additional credits through a mock purchase flow.

### Admin

- View users and credit balances.
- View recent resume analyses.
- View mock purchase history.
- Adjust user credits manually.
- View usage statistics.
- Export analysis data as CSV.

### AI Service

- Extracts text from PDF resumes.
- Detects basic resume metadata.
- Classifies likely career field based on detected skills.
- Recommends skills and learning resources.
- Scores resume quality based on detected sections.
- Does not store the original uploaded PDF long-term.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Frontend | React, TypeScript, Vite, CSS, lucide-react |
| Backend | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Flyway |
| AI Service | Python, FastAPI, pdfminer.six |
| Database | MySQL 8 |
| Auth | JWT access token + refresh token |
| DevOps | Docker Compose |

## Screenshots

Screenshots are generated from the current product UI style and stored in `docs/images/`.

To regenerate them on Windows:

```powershell
powershell -ExecutionPolicy Bypass -File docs\generate-screenshots.ps1
```

### Landing Page

![Landing page](docs/images/landing.png)

### Register

![Register](docs/images/register.png)

### Candidate Dashboard

![Candidate dashboard](docs/images/candidate-dashboard.png)

### Upload CV

![Upload CV](docs/images/upload-cv.png)

### Analysis Result

![Analysis result](docs/images/analysis-result.png)

### Analysis History

![Analysis history](docs/images/analysis-history.png)

### Credit Packages

![Credit packages](docs/images/credits.png)

### Admin Dashboard

![Admin dashboard](docs/images/admin-dashboard.png)

## Architecture

```text
React Frontend
  |
  | REST API + JWT
  v
Spring Boot Backend
  |
  | JPA/Flyway
  v
MySQL

Spring Boot Backend
  |
  | Multipart PDF request
  v
Python FastAPI AI Service
```

### Service Responsibilities

- `frontend/`: user interface for candidate and admin workflows.
- `backend/`: authentication, authorization, credit accounting, purchases, analysis persistence, admin APIs, CSV export.
- `ai-service/`: PDF parsing and resume analysis logic.

The backend is the source of truth for users, credits, purchases, and analysis history. The AI service is stateless and returns structured analysis JSON.

## Project Structure

```text
.
|-- ai-service/
|   |-- app/
|   |   |-- analyzer.py
|   |   |-- courses.py
|   |   `-- main.py
|   |-- tests/
|   |-- Dockerfile
|   `-- requirements.txt
|-- backend/
|   |-- src/main/java/com/resumeanalyzer/
|   |-- src/main/resources/db/migration/
|   |-- Dockerfile
|   `-- pom.xml
|-- frontend/
|   |-- src/
|   |-- Dockerfile
|   `-- package.json
|-- docs/
|   |-- images/
|   `-- screenshot-demo.html
|-- docker-compose.yml
|-- .env.example
`-- README.md
```

## Quick Start

### Prerequisites

- Docker Desktop
- Docker Compose

### Run The Full Stack

Copy the example environment file:

```bash
cp .env.example .env
```

Start all services:

```bash
docker compose up --build
```

Open the app:

```text
Frontend:          http://localhost:5173
Backend health:    http://localhost:8080/health
AI service health: http://localhost:8000/health
```

MySQL is exposed on host port `3307` by default to avoid conflicts with a local MySQL already using `3306`. Containers still communicate with MySQL internally through `mysql:3306`.

## Default Admin

The default admin is configured through environment variables:

```env
ADMIN_EMAIL=admin@resume-analyzer.local
ADMIN_PASSWORD=admin@resume-analyzer
```

Use these credentials to access the Admin section after signing in.

## Environment Variables

| Variable | Description | Default |
| --- | --- | --- |
| `MYSQL_DATABASE` | MySQL database name | `resume_analyzer` |
| `MYSQL_USER` | MySQL application user | `resume_user` |
| `MYSQL_PASSWORD` | MySQL application password | `resume_password` |
| `MYSQL_ROOT_PASSWORD` | MySQL root password | `root_password` |
| `MYSQL_HOST_PORT` | Host port mapped to MySQL | `3307` |
| `JWT_SECRET` | JWT signing secret | development placeholder |
| `ADMIN_EMAIL` | Seeded admin email | `admin@resume-analyzer.local` |
| `ADMIN_PASSWORD` | Seeded admin password | `admin@resume-analyzer` |
| `GOOGLE_CLIENT_ID` | Google OAuth client ID for future real Google verification | empty |
| `VITE_API_BASE_URL` | Frontend API base URL | `http://localhost:8080` |

## Local Development

### Backend

```bash
cd backend
mvn spring-boot:run
```

The backend expects MySQL and the AI service to be available. Docker Compose is the easiest way to run the full environment.

### AI Service

```bash
cd ai-service
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## API Overview

### Candidate APIs

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register candidate account |
| `POST` | `/api/auth/login` | Sign in with email/password |
| `POST` | `/api/auth/google` | Demo Google login |
| `POST` | `/api/auth/refresh` | Refresh access token |
| `GET` | `/api/me` | Current user profile |
| `GET` | `/api/me/credits` | Current credit balance |
| `POST` | `/api/analyses` | Upload and analyze resume PDF |
| `GET` | `/api/analyses` | Candidate analysis history |
| `GET` | `/api/analyses/{id}` | Analysis detail |
| `GET` | `/api/credit-packages` | Available credit packages |
| `POST` | `/api/purchases` | Mock purchase credits |

### Admin APIs

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/admin/users` | List users |
| `GET` | `/api/admin/analyses` | List recent analyses |
| `GET` | `/api/admin/purchases` | List purchases |
| `POST` | `/api/admin/users/{id}/credits/adjust` | Adjust user credits |
| `GET` | `/api/admin/stats` | Admin statistics |
| `GET` | `/api/admin/exports/analyses.csv` | Export analysis CSV |

## Verification

### AI Service

```bash
cd ai-service
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
pytest
```

### Backend

```bash
cd backend
mvn test
```

### Frontend

```bash
cd frontend
npm install
npm run build
```

### Docker Compose

```bash
docker compose config --quiet
```

## Security And Privacy Notes

- Passwords are hashed with BCrypt.
- Protected APIs require JWT authentication.
- Admin APIs require the `ADMIN` role.
- Resume PDFs are validated by size and extension.
- Original PDF files are not stored long-term.
- Mock Google login and mock purchases are intentionally simplified for the portfolio version.
- Replace default secrets before deploying publicly.

## Current Limitations

- Google login is currently demo-mode and does not verify a real Google ID token.
- Payment is a mock purchase flow and does not integrate with a real payment gateway yet.
- Resume analysis uses deterministic parsing and keyword-based recommendations.
- Advanced ATS scoring and job-description matching are planned for a later version.

## Roadmap

- Verify Google login with real Google OAuth.
- Integrate a real payment provider.
- Add job description matching.
- Improve ATS-style resume feedback.
- Add richer admin analytics and filtering.
- Add end-to-end tests for the full candidate flow.

## License

This project is licensed under the terms of the [LICENSE](LICENSE) file.
