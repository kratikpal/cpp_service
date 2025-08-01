# Cpp Service

This service provides an online C++ code compilation and execution API. It is part of a multi-language online compiler
system, designed to be used as a microservice within a larger architecture (see sibling services: java, python,
ApiGateway, eurekaServer).

## Features

- Accepts C++ code via REST API
- Compiles and executes code securely in a sandboxed environment
- Returns compilation output, execution output, and error messages
- Health check endpoint

## Project Structure

```
cpp/
├── src/
│   └── main/
│       ├── java/com/compiler/cpp/
│       │   ├── CppApplication.java           # Spring Boot main class
│       │   ├── controller/
│       │   │   ├── CppCompilerController.java # REST endpoints
│       │   │   └── HealthCheck.java           # Health check endpoint
│       │   ├── dto/
│       │   │   ├── CodeRequest.java           # Request DTO
│       │   │   └── CodeResponse.java          # Response DTO
│       │   └── service/
│       │       └── CppCompilerService.java    # Compilation logic
│       └── resources/
│           └── application.yml                # Spring config
├── build.gradle                               # Gradle build file
└── ...
```

## API Endpoints

### 1. Compile and Run C++ Code

- **POST** `/cpp/compile`
- **Request Body:**
  ```json
  {
    "code": "#include <iostream>\nint main() { std::cout << \"Hello, World!\"; return 0; }"
  }
  ```
- **Response:**
  ```json
  {
    "output": "Hello, World!",
    "errors": "",
    "success": true
  }
  ```

### 2. Health Check

- **GET** `/cpp/health`
- **Response:**
  ```json
  { "status": "UP" }
  ```

## How It Works

- Receives C++ code as a string
- Writes code to a temporary file
- Invokes `g++` to compile the code
- Runs the compiled binary in a restricted environment
- Captures stdout, stderr, and exit status
- Returns results in a JSON response

## Prerequisites

- Java 17+
- Gradle
- g++ (GNU C++ compiler) installed and available in PATH

## Build & Run

### Build

```
./gradlew build
```

### Run (Standalone)

```
./gradlew bootRun
```

### Run (JAR)

```
java -jar build/libs/cpp-0.0.1-SNAPSHOT.jar
```

## Configuration

Edit `src/main/resources/application.yml` for port and other Spring Boot settings.

## Security Notes

- Code execution is sandboxed, but always review and harden security for production use.
- Consider using containers or VMs for additional isolation.

## Example Usage (cURL)

```
curl -X POST http://localhost:8080/cpp/compile \
  -H "Content-Type: application/json" \
  -d '{"code": "#include <iostream>\\nint main() { std::cout << \\\"Hello!\\\"; return 0; }"}'
```

