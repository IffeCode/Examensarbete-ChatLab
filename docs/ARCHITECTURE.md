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

