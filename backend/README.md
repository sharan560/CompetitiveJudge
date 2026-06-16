# Judge Proof of Concept (Phase 0)

This is the mandatory Phase 0 POC for the Competitive Programming Platform.
It contains the integrated `ProcessBuilder` execution engine inside Spring Boot.

## Prerequisites
- Java 21
- Maven
- For full local testing, you need `gcc`, `g++`, and `python` installed and available in your system's PATH.

## Endpoints

### 1. Health Check
Checks if compilers are available in the system environment.
`GET /health`

### 2. Test Judge
Compiles and executes code in a temporary directory and applies timeouts and memory limits.
`POST /judge/test`

**Example Request:**
```json
{
  "language": "cpp",
  "sourceCode": "#include <iostream>\nusing namespace std;\nint main() { cout << \"Hello World\"; return 0; }",
  "expectedOutput": "Hello World",
  "timeLimit": 2
}
```

## How to Run Locally
1. Navigate to the `backend` directory.
2. Run `mvn spring-boot:run`.
3. Test using Postman or `curl`.

## Deployment to Render
To verify the Render environment:
1. Push this `backend` directory to a GitHub repository.
2. Create a new **Web Service** on Render.
3. Connect the repository.
4. Set the Environment to `Java`.
5. Build Command: `mvn clean package`
6. Start Command: `java -jar target/judge-poc-0.0.1-SNAPSHOT.jar`

After deployment, hit the `/health` endpoint to see which runtimes Render has installed by default.
