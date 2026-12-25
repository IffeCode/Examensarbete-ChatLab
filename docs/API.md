# ChatLab - API Documentation

## Overview

ChatLab provides a REST API for interacting with AI providers and 
comparing responses from multiple AI agents.

The backend is built with Java, Spring Boot and LangChain4j.

## Base URL

http://localhost:8080

## Endpoints

### 1. Health Check

**GET** `/api/health`

Checks whether the application is running.

Example response:

```json
{
  "status": "UP",
  "application": "ChatLab"
}
```

### 2. Chat

**POST** `/api/chat`

Sends a message to one selected AI provider.

Request body:

```json
{
  "message": "Explain REST APIs.",
  "provider": "groq"
}
```

Supported providers:

- `groq`
- `ollama`

Example response:

```json
{
  "response": "A REST API...",
  "provider": "Groq",
  "model": "openai/gpt-oss-20b"
}
```

### 3. AI Comparison

**POST** `/api/chat/compare`

Sends the same prompt to Groq and Ollama in parallel.

Request body:

```json
{
  "message": "Explain dependency injection."
}
```

Example response:

```json
{
  "results": [
    {
      "provider": "Groq",
      "model": "openai/gpt-oss-20b",
      "response": "Response from Groq.",
      "error": null
    },
    {
      "provider": "Ollama",
      "model": "qwen3.5:2b",
      "response": "Response from Ollama.",
      "error": null
    }
  ],
  "comparison": true
}
```

Each provider is handled independently.
If one provider fails, the other provider can still return its response.

## Error Handling

ChatLab uses a standardized JSON structure for API errors.

### Validation Error

HTTP 400 - Bad Request

Example:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "validationErrors": {
    "message": "Message cannot be empty!"
  }
}
```

### AI Providers Unavailable

HTTP 503 - Service Unavailable

Returned when both AI providers fail during comparison.

Example:

```json
{
  "status": 503,
  "error": "Service Unavailable",
  "message": "Both AI providers are currently unavailable!",
  "validationErrors": null
}
```

### Individual Provider Failure

HTTP 200 - OK

If only one provider fails, the comparison endpoint returns the successful response together with an error for the failed provider.

## Validation Rules

- Messages cannot be empty.
- Messages cannot contain only whitespace.
- Maximum message length: 10,000 characters.
- Chat requests must specify a supported provider.

## Technologies

- Java 25
- Spring Boot
- Maven
- LangChain4j
- PostgreSQL
- Groq API
- Ollama
- React
- TypeScript