# EduShild

EduShild is a student-support portal with a React frontend, Spring Boot API, and PostgreSQL database.

## Run the full app locally

Requirements: Docker Desktop with Docker Compose.

1. Copy `.env.example` to `.env`:

   ```powershell
   Copy-Item .env.example .env
   ```
2. Replace the sample database passwords and admin password. The admin password must be at least 12 characters. Set `JWT_SECRET` to a base64-encoded random key of at least 32 bytes. In PowerShell, generate one with:

   ```powershell
   $bytes = New-Object byte[] 32
   $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
   $rng.GetBytes($bytes)
   [Convert]::ToBase64String($bytes)
   $rng.Dispose()
   ```

   Keep `.env` private; it is ignored by Git.
3. From the project root, run:

   ```powershell
   docker compose up --build
   ```

4. Open [http://localhost:5173](http://localhost:5173) and sign in to the administrator portal with `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` from `.env`.

The administrator can register students and update their marks and attendance. Students can sign in with a one-time email code, view their progress, and ask study questions.

To enable student sign-in, configure the SMTP variables in `.env`. To enable study-question answers, configure `AI_API_KEY` and, if needed, `AI_BASE_URL` and `AI_MODEL`. These integrations are optional; the rest of the portal runs without them.

Stop the services with `Ctrl+C`, or run `docker compose down`. Database data is stored in the `postgres_data` Docker volume and is preserved when containers stop.

## Run frontend and backend separately

The frontend requires Node.js 22 or later. The backend targets Java 25 LTS and uses Spring Boot 3.5, Maven, and PostgreSQL 17. Start PostgreSQL and the backend using the settings in `docker-compose.yml`, then run:

```powershell
npm ci
npm run dev
```

By default, the frontend calls the API at `http://localhost:8080`. Set `VITE_API_URL` to override it.

## Deploy the Java API to Render

The root `render.yaml` defines a Render web service for the Java API and a PostgreSQL database in Singapore. Connect this repository to Render as a Blueprint and provide `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD` when prompted. Render generates the JWT secret. The backend accepts Render's PostgreSQL connection string and adapts it to the JDBC URL format.

This Blueprint uses Render's free plans for a no-cost preview. Free web services can sleep when idle, and free PostgreSQL databases expire after 30 days. Do not store real student data on the free plan; upgrade to persistent paid plans before using real accounts.

After the API deploys, add a GitHub Actions repository variable named `VITE_API_URL` with the API's Render URL (for example, `https://your-api.onrender.com`, without a trailing slash). The Pages workflow will then build the frontend against the hosted Java API. The workflow intentionally fails if this variable is missing rather than publishing a broken localhost connection.
