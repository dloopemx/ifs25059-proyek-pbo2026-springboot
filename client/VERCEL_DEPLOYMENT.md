# Vercel deployment notes for COMPETIA

The frontend is built from the `client` directory. The Spring Boot backend must be deployed separately on a host that supports Java.

## Configure the backend URL

In Vercel, open the COMPETIA frontend project:

1. Open **Settings → Environment Variables**.
2. Add `VITE_API_URL`.
3. Set its value to the public HTTPS origin of the deployed Spring Boot backend, for example `https://your-backend.example.com`.
4. Enable it for **Production** (and **Preview** if preview deployments should use the same backend).
5. Redeploy the frontend so Vite can embed the variable into the production bundle.

Use only the backend origin: do not add `/api` to the end, and do not set this variable to the Vercel frontend domain. The frontend appends its own `/api/...` paths.

## Vercel frontend settings

- Root Directory: `client`
- Framework: Vite
- Build Command: `npm run build`
- Output Directory: `dist`

The existing `client/vercel.json` rewrite is for frontend routes. API requests must use the absolute backend origin configured by `VITE_API_URL`; otherwise a request such as `/api/teams` can be handled by the frontend rewrite and return HTML instead of the JSON list expected by the Team Finder.

## Quick verification

After redeployment, open browser Developer Tools → Network → Fetch/XHR. Confirm that:

- `/api/teams` is requested from the backend domain, not the Vercel frontend domain.
- The request returns HTTP 200 with a JSON array response.
- The Console has no `filter is not a function` error.

Do not put backend secrets or API keys in `VITE_API_URL` or any other `VITE_*` variable. Vite exposes these values to browser code.
