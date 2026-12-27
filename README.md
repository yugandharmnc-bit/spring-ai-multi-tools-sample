# Spring AI Multiple Tools Sample

A complete Spring Boot chat sample using Spring AI `ChatClient`, OpenAI, REST, and a small browser chat UI. The model can choose among calculator, date/time, and unit conversion tools.

The browser UI and chat endpoint require a signed-in user. This sample uses one in-memory demo user configured from environment variables, Spring Security sessions, CSRF protection, and BCrypt password hashing. Tool methods validate their arguments and have no filesystem, network, or payment side effects.

## Tools

| Tool | What it does |
| --- | --- |
| `add` | Adds two numbers |
| `subtract` | Subtracts one number from another |
| `multiply` | Multiplies two numbers |
| `divide` | Divides two numbers and rejects division by zero |
| `getCurrentDateTime` | Gets the current date/time in an IANA time zone |
| `celsiusToFahrenheit` | Converts Celsius to Fahrenheit |
| `kilometersToMiles` | Converts kilometers to miles |

## Requirements

- Java 21+
- Maven 3.9+
- An OpenAI API key with API credits

## Run

In PowerShell:

```powershell
cd C:\Users\PC\Documents\Codex\2026-12-13\c\outputs\spring-ai-multi-tools-sample
$env:OPENAI_API_KEY = "your-api-key"
$env:APP_USERNAME = "demo"
$env:APP_PASSWORD = "replace-with-a-long-random-password"
mvn spring-boot:run
```

`APP_PASSWORD` must be at least 12 characters. Open `http://localhost:8085`; Spring Security redirects you to its sign-in page. Sign in with `APP_USERNAME` and `APP_PASSWORD`, then use the chat UI. Use **Log out** in the upper right to end the session.

The login is for local demonstration and stores one account in application memory. Use a persistent identity provider and HTTPS before deploying this outside a trusted local environment. Never commit credentials to the properties file.

## Try the tools

Prompts you can enter in the browser:

- `What is 145.75 divided by 3.5? Use the calculator.`
- `What time is it in Asia/Kolkata?`
- `Convert 25 Celsius to Fahrenheit and 10 kilometers to miles.`
- `Calculate (12 + 8) multiplied by 7, then convert 5 kilometers to miles.`

The REST endpoint is `POST http://localhost:8085/api/chat` with `Content-Type: application/json`:

```json
{
  "message": "Convert 25 Celsius to Fahrenheit."
}
```

Example PowerShell request:

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8085/api/chat" `
  -ContentType "application/json" `
  -Body '{"message":"What time is it in Asia/Kolkata?"}'
```

The endpoint is protected by a session login and CSRF token. For browser requests, the page obtains the token from `GET /api/csrf` and sends it in the returned header. For Postman, first sign in through the browser and use that session cookie, then obtain `/api/csrf` and send the returned token header with the POST. A missing or invalid token is rejected by Spring Security.

API keys are read from `OPENAI_API_KEY`; keep secrets out of `application.properties` and source control.
