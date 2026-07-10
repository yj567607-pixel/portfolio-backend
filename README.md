# Portfolio Backend — Spring Boot + MongoDB

Production-ready REST API for a portfolio website: contact form (saved to DB + email
notification), projects CRUD, health check, Swagger docs, global exception handling,
and simple admin-key protection for write endpoints.

## Tech

Java 17 · Spring Boot 3.3 · Spring Data MongoDB · Spring Validation · Spring Mail ·
springdoc-openapi (Swagger UI) · Lombok · Docker

## Project structure

```
src/main/java/com/indra/portfolio/
  config/       CORS, Swagger, Admin auth filter
  controller/   REST endpoints
  dto/          Request/response objects + validation rules
  model/        MongoDB documents
  repository/   Spring Data Mongo repositories
  service/      Business logic
  exception/    Custom exceptions + global handler
frontend-integration/   Example React client code
Dockerfile
render.yaml
.env.example
```

## API Endpoints

| Method | Path                   | Auth        | Purpose                |
| ------ | ---------------------- | ----------- | ---------------------- |
| POST   | /api/contact           | public      | Submit contact form    |
| GET    | /api/contact/messages  | X-Admin-Key | List all messages      |
| PUT    | /api/contact/{id}/read | X-Admin-Key | Mark message read      |
| DELETE | /api/contact/{id}      | X-Admin-Key | Delete message         |
| GET    | /api/projects          | public      | List all projects      |
| GET    | /api/projects/featured | public      | List featured projects |
| GET    | /api/projects/{id}     | public      | Get one project        |
| POST   | /api/projects          | X-Admin-Key | Create project         |
| PUT    | /api/projects/{id}     | X-Admin-Key | Update project         |
| DELETE | /api/projects/{id}     | X-Admin-Key | Delete project         |
| GET    | /api/health            | public      | Health check           |
| GET    | /swagger-ui.html       | public      | Interactive API docs   |

---

## 1. Local setup

```bash
cp .env.example .env      # fill in real values
mvn clean install
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`. Open `http://localhost:8080/swagger-ui.html`
to test every endpoint interactively before touching the frontend at all.

You need a MongoDB URI even locally — either install MongoDB locally
(`mongodb://localhost:27017/portfolio_db`) or just point straight at your Atlas
cluster from step 2 (recommended, one less thing to manage).

---

## 2. MongoDB Atlas setup (free, permanent database)

1. Go to https://www.mongodb.com/cloud/atlas/register and create a free account.
2. Create a **free M0 cluster**.
3. **Database Access** → add a database user (username + password) — save these.
4. **Network Access** → Add IP Address → choose **Allow Access from Anywhere**
   (`0.0.0.0/0`). This is required because Render's servers don't have a fixed IP —
   without this, your backend will randomly fail to connect after every deploy.
5. **Connect** → Drivers → copy the connection string, it looks like:
   ```
   mongodb+srv://<username>:<password>@cluster0.xxxxx.mongodb.net/?retryWrites=true&w=majority
   ```
6. Add your database name into it: `.../portfolio_db?retryWrites=true&w=majority`
7. This is your `MONGODB_URI`.

This connection is a real network connection managed by the MongoDB driver — it
automatically reconnects on network blips, so you don't need to "keep it alive"
manually. The only things that actually break this connection permanently are:
wrong password, wrong IP whitelist, or the free cluster being paused after long
inactivity (Atlas auto-pauses free clusters after ~60 days with zero activity —
just click Resume in the dashboard if that ever happens).

---

## 3. Deploy the backend (Render)

1. Push this whole `portfolio-backend/` folder to a **GitHub repo**.
2. Go to https://render.com → New → **Web Service** → connect your GitHub repo.
3. Render will detect the `Dockerfile` automatically (or the included `render.yaml`
   if you use "New from Blueprint" instead — either works).
4. Set **Environment Variables** in the Render dashboard:
   - `MONGODB_URI` = your Atlas connection string or a local MongoDB URI
   - `FRONTEND_URLS` = `https://your-frontend.vercel.app` (add more, comma
     separated, once you know your deployed frontend URL — e.g. also keep
     `http://localhost:5173` while developing)
   - `ADMIN_API_KEY` = any long random string, this protects your write endpoints
   - `MAIL_USERNAME` / `MAIL_PASSWORD` = Gmail address + an **App Password**
     (Google Account → Security → 2-Step Verification → App Passwords). Do NOT
     use your real Gmail password, it will simply fail.
   - `NOTIFICATION_EMAIL` = where you want to receive contact-form alerts
5. Deploy. Render builds the Docker image and gives you a URL like
   `https://portfolio-backend-xxxx.onrender.com`.
6. Test it: `https://portfolio-backend-xxxx.onrender.com/api/health` should return
   `{"success":true, "data":{"status":"UP"}}`.

**Free tier note:** Render's free web services sleep after 15 minutes of no
traffic, and the next request takes ~30-50 seconds to wake up (this is a Render
limitation, not a bug in this code). Two ways to avoid this being annoying:

- Use a free uptime pinger like https://uptimerobot.com to hit `/api/health`
  every 5 minutes — keeps it always warm.
- Or upgrade to Render's paid tier later if this becomes a real product.

---

## 4. Deploy the frontend (React)

1. In your React project, set the API base URL as an environment variable —
   see `frontend-integration/.env.example` and `frontend-integration/client.js`
   for the pattern (never hardcode the URL directly in components).
2. Push the React repo to GitHub.
3. Go to https://vercel.com (or Netlify) → New Project → import the repo.
4. Set environment variable in the dashboard:
   - `VITE_API_BASE_URL` = `https://portfolio-backend-xxxx.onrender.com`
5. Deploy. Copy the resulting frontend URL (e.g. `https://indra-portfolio.vercel.app`).
6. **Go back to Render** and update `FRONTEND_URLS` to include this exact URL,
   then redeploy the backend. This step is the one people most often forget —
   if you skip it, every request from the live frontend will fail with a CORS
   error in the browser console even though the API itself works fine in Postman.

---

## 5. How the connection stays reliable

- **Frontend → Backend**: plain HTTPS `fetch` calls to the Render URL. As long as
  `VITE_API_BASE_URL` (frontend) and `FRONTEND_URLS` (backend CORS whitelist)
  match exactly — including `https://` and no trailing slash — this never breaks.
- **Backend → MongoDB**: handled by the official MongoDB Java driver inside Spring
  Data. It maintains a connection pool and auto-reconnects on network blips by
  itself; you don't write any reconnect logic. The only real failure modes are
  the ones listed in step 2 (wrong URI, IP not whitelisted, cluster paused).
- **On every Render redeploy**, environment variables persist automatically —
  you don't need to re-enter them.

## 6. Common errors & fixes

| Symptom                                 | Cause                                       | Fix                                                                           |
| --------------------------------------- | ------------------------------------------- | ----------------------------------------------------------------------------- |
| CORS error in browser console           | Frontend URL not in `FRONTEND_URLS`         | Add exact URL, redeploy backend                                               |
| `MongoTimeoutException` on startup      | IP not whitelisted in Atlas                 | Network Access → Allow from Anywhere                                          |
| 401 on POST/PUT/DELETE                  | Missing/wrong `X-Admin-Key` header          | Send header matching `ADMIN_API_KEY`                                          |
| First request after idle takes ~40s     | Render free tier cold start                 | Use UptimeRobot ping, or upgrade plan                                         |
| Emails not sending                      | Using real Gmail password                   | Generate a Google **App Password** instead                                    |
| 400 with field errors on contact submit | Validation failed (see `ContactRequestDTO`) | Check `message` field in the JSON response — it tells you exactly which field |

## 7. Testing without a frontend

Once deployed, test directly with curl:

```bash
curl -X POST https://your-backend.onrender.com/api/contact \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","email":"test@test.com","subject":"Hi","message":"Hello there, testing!"}'
```

Or just open `/swagger-ui.html` on your deployed backend URL and click "Try it out".
