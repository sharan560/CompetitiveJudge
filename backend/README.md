# Judge Engine (Backend)

This is the fully integrated Spring Boot Judge Engine for the Competitive Programming Platform.
It uses `ProcessBuilder` to compile and execute submissions natively. To guarantee that `gcc`, `g++`, and `python3` are always available in production, this service is deployed using a custom Docker container.

## Prerequisites (Local Testing)
- Java 21
- Maven
- (Optional but recommended) Docker Desktop

## Endpoints

### 1. Health Check
Checks if compilers are available in the container environment.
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

## How to Run Locally with Docker (Recommended)
This method perfectly simulates the production Render environment.
1. Build the image: `docker build -t cp-judge-backend .`
2. Run the container: `docker run -p 8080:8080 cp-judge-backend`
3. The server will be available at `http://localhost:8080`. Try hitting `/health`.

## How to Run Locally without Docker
1. Ensure `gcc`, `g++`, and `python` are installed and added to your system PATH.
2. Run `mvn spring-boot:run`.

## Deployment to Render
1. Push this code to your GitHub repository.
2. Create a new **Web Service** on Render.
3. Connect your repository.
4. Set the Environment to **Docker**.
5. Render will automatically detect the `Dockerfile`, build the image with Java, GCC, and Python, and run it.
