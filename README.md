# CodeSage

CodeSage is an AI-powered distributed code review platform built with a microservices architecture. It integrates Google Gemini API for automated code analysis, Kafka for asynchronous event processing, Redis for review caching, and MongoDB for data storage.

## Architecture

The platform consists of 5 independently deployable microservices:

1. **api-gateway (Port 8080)**: Routes traffic to respective services.
2. **auth-service (Port 8081)**: Manages JWT-based authentication and user profiles. Uses MongoDB.
3. **review-service (Port 8082)**: Accepts code submissions, caches results in Redis to reduce redundant Gemini API calls, and publishes events to Kafka.
4. **analysis-service (Port 8083)**: Consumes review requests from Kafka, interacts with the Google Gemini API to analyze the code, and publishes results back to Kafka.
5. **notification-service (Port 8084)**: Consumes analysis results and notifies users (via logs/WebSockets).

## Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- Google Gemini API Key

## Getting Started

1. **Start the Infrastructure**
   ```bash
   docker-compose up -d
   ```
   This will start Zookeeper, Kafka, Redis, and MongoDB.

2. **Configure Gemini API Key**
   In `analysis-service/src/main/resources/application.yml`, replace the default placeholder with your actual Gemini API key, or export it as an environment variable:
   ```bash
   export GEMINI_API_KEY=your_actual_api_key_here
   ```

3. **Build the Project**
   ```bash
   mvn clean install
   ```

4. **Run the Microservices**
   You can run each service individually via your IDE, or using Maven:
   ```bash
   mvn spring-boot:run -pl api-gateway
   mvn spring-boot:run -pl auth-service
   mvn spring-boot:run -pl review-service
   mvn spring-boot:run -pl analysis-service
   mvn spring-boot:run -pl notification-service
   ```

## Workflow Example
1. A POST request is made to `http://localhost:8080/api/review/submit` containing a code snippet.
2. The `api-gateway` routes this to the `review-service`.
3. The `review-service` checks Redis for a cached analysis of this code.
   - If found, it returns the cached result.
   - If not found, it publishes a `review-requests` event to Kafka and returns an acknowledgement to the user.
4. The `analysis-service` consumes the event, sends the code to the Gemini API, and publishes the AI's response to the `review-results` Kafka topic.
5. The `notification-service` consumes the result and pushes the final analysis back to the user.
