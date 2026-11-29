# Spring AI Chat — Render Free Deployment

A Spring Boot 3.5 + Spring AI 1.1 chat application with a web UI and REST API.

## Endpoints
- `/` — chat UI
- `POST /api/chat` with `{"message":"hello"}` — chat API
- `/api/status` — mode (demo/ai) and model
- `/actuator/health` — health check

## CRUD API
- `GET /api/messages` — list all saved chats
- `GET /api/messages/{id}` — get one
- `POST /api/messages` with `{"message":"hi"}` — create + generate reply
- `PUT /api/messages/{id}` with `{"message":"edit"}` — update + regenerate reply
- `DELETE /api/messages/{id}` — delete

Storage is in-memory (resets on restart). The UI at `/` provides full CRUD controls.

## Modes
- Without `OPENAI_API_KEY`: demo mode (app works, replies generated locally).
- With `OPENAI_API_KEY` set: real model replies via Spring AI's `ChatClient`.

## Deploy on Render (free, no card)
1. Sign up at https://dashboard.render.com/register (GitHub login works).
2. Open this Blueprint URL:
   `https://render.com/deploy?repo=https://github.com/Kanduku/spring-ai-free`
3. Click **Apply**. Render builds the Dockerfile and starts the service.
4. Your permanent URL: `https://spring-ai-free.onrender.com`

## Notes
- Render Free web services sleep after ~15 minutes idle; first request after sleep takes ~1 minute.
- To enable real AI: add environment variable `OPENAI_API_KEY` in the Render service dashboard and redeploy/restart.
