# SOC Sentinel — Frontend (React + Vite)

Independent client application running on port `5173`. Communicates exclusively with the Spring Boot backend via Axios REST API calls (`VITE_API_BASE_URL`).

## Setup & Commands

```powershell
Copy-Item .env.example .env
npm install
npm run dev      # http://localhost:5173
npm run build    # Production bundle check
npm test         # Vitest + React Testing Library
```
