# ChatLab - Backend Architecture

## Overview

ChatLab uses a layered backend architecture built with Java 
and Spring Boot.

The backend is responsible for receiving API request, validating input,
commucating with AI providers and returning repsonses to 
the frontend.

## Architecture Layers

### 1. Controller Layer

The controller layer handles incoming HTTP requests.

Responsibilities:
- Receive request from the frontend.
- Validate incoming request data.
- Forward requests to the appropriate services.
- Return responses to the client.

Main components:
- ChatController
- ComparisonController

### 2. Service Layer

The service layer contains the application's business logic.

Responsibilities:
- Coordinate AI provider requests.
- Handle comparison mode.
- Process responses from multiple AI providers.
- Handle individual provider failures.

Main components:
- `ComparisonService`

### 3. Provider Layer

The provider layer separates the application from individual AI services.

ChatLab currently supports two AI providers:

- **Groq** – Cloud-based AI inference.
- **Ollama** – Locally hosted AI models.

Both providers implement the `AIProvider` interface.

`AIProviderFactory` selects the appropriate provider based on the requested provider name.

Main components:
- `AIProvider`
- `GroqProvider`
- `OllamaProvider`
- `AIProviderFactory`

### 4. DTO Layer

Data Transfer Objects (DTOs) define the structure of data exchanged through the API.

Main components:
- `ChatRequest`
- `ChatResponse`
- `ComparisonRequest`
- `ComparisonResponse`
- `ComparisonResult`
- `ApiErrorResponse`

### 5. Exception Handling

`GlobalExceptionHandler` provides centralized exception handling.

It handles validation errors and service availability errors, returning standardized JSON error responses.

## Request Flow

### Single AI Request

1. The frontend sends a request to `/api/chat`.
2. `ChatController` receives and validates the request.
3. `AIProviderFactory` selects the requested AI provider.
4. The selected provider generates a response.
5. `ChatController` returns the response to the frontend.

### Comparison Request

1. The frontend sends a request to `/api/chat/compare`.
2. `ComparisonController` receives and validates the request.
3. `ComparisonService` requests responses from Groq and Ollama in parallel.
4. Each provider returns a response or an error.
5. `ComparisonService` collects the results.
6. `ComparisonController` returns the comparison response to the frontend.

## External Integrations

| Integration | Purpose |
|---|---|
| Groq API | Cloud-based AI response generation |
| Ollama | Local AI model execution |
| PostgreSQL | Relational database |

## Configuration

Application configuration is managed through Spring Boot properties.

Sensitive configuration values, such as API keys and database passwords, are supplied through environment variables rather than hardcoded in the source code.

## Future Development

This document will be updated as the backend architecture evolves and new features are implemented.