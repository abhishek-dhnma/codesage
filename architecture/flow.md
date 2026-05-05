# CodeSage Architecture & Flow

## High Level Architecture

The system uses an event-driven microservices architecture. 

1. **API Gateway**: Acts as the single entry point. It serves the UI and routes HTTP requests to the backend services.
2. **Review Service**: Handles the ingestion of code snippets. It checks Redis for caching and persists the incoming request to MongoDB before dispatching it asynchronously.
3. **Kafka**: The message broker that decouples the services. It has two main topics: `review-requests` and `review-results`.
4. **Analysis Service**: A worker service that listens to Kafka, calls the Gemini API (or a mock), and pushes the results back to Kafka.
5. **Notification Service**: Listens for the completed results and stores them temporarily so the UI can poll and fetch them.

## Sequence Diagram

Below is the flow of a code review request. (If your IDE supports Mermaid, this will render as a diagram).

```mermaid
sequenceDiagram
    participant U as UI (Browser)
    participant G as API Gateway
    participant R as Review Service
    participant K as Kafka Broker
    participant A as Analysis Service
    participant N as Notification Service
    participant M as MongoDB
    participant Re as Redis

    U->>G: POST /api/review/submit {code}
    G->>R: Route to Review Service
    
    R->>Re: Check Cache for Code
    alt Cache Hit
        R-->>U: Return Cached Result
    else Cache Miss
        R->>M: Save Review state as PENDING
        R->>K: Publish to 'review-requests' topic
        R-->>U: Return generated reviewId
        
        note over U, N: UI begins polling for results
        loop Every 2 seconds
            U->>G: GET /api/notifications/{reviewId}
            G->>N: Route to Notification Service
            N-->>U: Return status: PENDING
        end

        K-->>A: Consume 'review-requests' message
        A->>A: Process Code with Gemini API
        A->>K: Publish to 'review-results' topic
        
        K-->>N: Consume 'review-results' message
        N->>N: Save result to Memory/DB
        
        U->>G: GET /api/notifications/{reviewId}
        G->>N: Route to Notification Service
        N-->>U: Return status: COMPLETED with payload
    end
```
