# AiCommentor

An AI-powered Java documentation engine that automatically generates and injects inline comments into Java source files using a local LLM. Point it at any Java project folder, and it scans every method, sends each one to an AI model, and writes the generated documentation directly back into your source files — all triggered by a single API call, with real-time progress streamed via SSE.

---

## What It Does

Most Java projects are underdocumented. Writing comments manually is tedious and developers skip it. AiCommentor automates this completely — it reads your Java code at the AST level, understands each method, generates meaningful documentation, and writes it back into the file. The original code is untouched; only comments are added.

---

## How It Works

```
POST /api/comments/  { "path": "G:\\myproject" }
         │
         ▼
  ProjectJob created (H2 file database)
  SSE connection opened (real-time progress)
         │
         ▼
  Scan all .java files → save JobFile records
         │
         ▼
  JGit: init repo → initial commit → checkout AI_COMMENTOR_BRANCH
         │
         ▼
  JavaParser: parse every method → hash signature → save to DB
              cache method body in Redis (1hr TTL)
         │
         ▼
  For each method → call Llama3 via Spring AI (sequential, single-threaded)
         │
         ▼
  Save AI response as MethodComment (H2 database)
         │
         ▼
  Reparse file → match method by hash → inject comment via AST
  Write file to disk (once per file)
         │
         ▼
  Mark job COMPLETED → SSE emits final status to client
```

---

## Tech Stack

| Technology | Role |
|---|---|
| Java 21 | Core language |
| Spring Boot 3 | Application framework |
| Spring AI | ChatClient integration with local LLM |
| JavaParser | AST-level Java source parsing and comment injection |
| H2 (file-based) | Job state persistence — survives restarts, no setup needed |
| Redis | Method body cache with 1-hour TTL |
| JGit | Git branch isolation for AI changes |
| SSE (Server-Sent Events) | Real-time job progress streaming to client |
| Llama3 (via Ollama) | Local AI model for comment generation |
| Lombok | Boilerplate reduction |
| Maven | Build tool |

---

## Architecture

### Event-Driven Pipeline

Every stage of the pipeline is decoupled via Spring ApplicationEvents:

```
ProjectJobQueueEvent      → triggers file scanning
GitEnvPreparedEvent       → triggers Java parsing
MethodDiscoveredEvent     → triggers AI generation (async)
AiResponseGeneratedEvent  → triggers comment extraction and save
FileReadyForWriteEvent    → triggers AST comment injection and file write
FileProcessedEvent        → triggers job completion check
```

Each stage is independent — the scanner does not know about AI, AI does not know about file writing. Adding a new stage means adding one listener.

### Data Model

```
ProjectJob
  └── JobFile (one per .java file)
        └── FileMethod (one per method)
              └── MethodComment (AI-generated comment)

Redis: FileMethodCache
  key   → methodHash (SHA-256 of class + method + params)
  value → method body text
  TTL   → 3600 seconds
```

---

## Prerequisites

- Java 21
- Maven
- Redis running locally
- Ollama installed with Llama3 pulled

> **No database setup required** — H2 file-based database is bundled and starts automatically. Data is stored in `./data/testdb` and survives application restarts.

```bash
# install and run llama3
ollama pull llama3
ollama run llama3
```

---

## Setup

### 1. Clone the repository

```bash
git clone https://github.com/arjunchy/AiCommentor.git
cd AiCommentor
```

### 2. application.properties (already configured)

```properties
# H2 File-Based Database (no setup needed, data survives restarts)
spring.datasource.url=jdbc:h2:file:./data/testdb;AUTO_SERVER=TRUE
spring.datasource.username=username
spring.datasource.password=password
spring.datasource.driver-class-name=org.h2.Driver

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# H2 Console (view your data in browser)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.timeout=60000

# Spring AI - Ollama
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=llama3
```

### 3. Start required services

```bash
# Terminal 1 — start Redis
redis-server

# Terminal 2 — start Ollama with Llama3
ollama run llama3
```

### 4. Run the application

```bash
# Terminal 3
mvn spring-boot:run
```

App starts on `http://localhost:8080`

---

## Usage

### Step 1 — Submit a project for commenting

```bash
curl -X POST http://localhost:8080/api/comments/ \
  -H "Content-Type: application/json" \
  -d '{"path": "C:\\path\\to\\your\\java\\project"}'
```

Response:
```json
{
  "jobId": "7fbc94cb-8a27-4031-96a3-39aa709cfaec",
  "type": "QUEUED",
  "message": "Project myproject for auto comment generation",
  "timestamp": "2026-06-03T03:33:10.023Z"
}
```

### Step 2 — Watch real-time progress via SSE

```
GET http://localhost:8080/api/comments/sse/{jobId}
```

SSE status stream:
```
QUEUED                    → job created
GIT_ENVIRONMENT_SET       → branch AI_COMMENTOR_BRANCH created
PROJECT_SCANNED           → all Java files found, methods discovered
PROCESSING                → AI generating comments per method
COMMENTS_GENERATED_BY_AI  → comment saved for a method
FILE_PROCCESSED           → file written with AI comments
COMPLETED                 → entire project done
```

### Step 3 — Check your files

Open the target Java files — AI-generated comments are written directly into the source. All changes are on the `AI_COMMENTOR_BRANCH` git branch, leaving your original code on `master` untouched.

```bash
cd your-project-folder
git branch                           # confirm you are on AI_COMMENTOR_BRANCH
git diff master..AI_COMMENTOR_BRANCH # see exactly what AI added
```

### Step 4 — View database (optional)

Open `http://localhost:8080/h2-console` in your browser:
```
JDBC URL:  jdbc:h2:file:./data/testdb
Username:  username
Password:  password
```

You can see all jobs, files, methods and comments stored in the database.

---

## Example Output

**Before:**
```java
public int fibonacci(int n) {
    if (n <= 1) return n;
    return fibonacci(n - 1) + fibonacci(n - 2);
}
```

**After:**
```java
/* Calculates the nth Fibonacci number using recursion.
   Base case returns n when n is 0 or 1.
   Recursive case sums the two preceding Fibonacci values. */
public int fibonacci(int n) {
    if (n <= 1) return n;
    return fibonacci(n - 1) + fibonacci(n - 2);
}
```

---

## Key Design Decisions

**Why event-driven architecture?**
Each pipeline stage has different performance characteristics — scanning is fast I/O, git setup is a blocking call, AI generation is slow (10-30 seconds per method). Events decouple every stage completely. The scanner does not wait for AI. AI does not wait for file writing. Each stage just fires an event when done and the right listener picks it up.

**Why Redis for method bodies?**
The parser finishes quickly and discovers all methods. AI processes one method at a time, slowly. Redis stores the method body temporarily so the parser can finish without waiting, and each async AI worker fetches exactly what it needs exactly when it needs it. The 1-hour TTL ensures no memory leaks if a method is never processed.

**Why a single-threaded async executor?**
Local LLMs are CPU/GPU bound. Firing concurrent requests overwhelms the model and degrades total throughput. A single-threaded executor with a queue of 50 gives stable, predictable sequential processing without crashing the model server.

**Why JavaParser instead of string manipulation?**
String replacement is fragile and can corrupt code formatting or miss edge cases. JavaParser reads the file as an Abstract Syntax Tree — it understands code structure. Injecting comments via `method.setBlockComment()` and printing the AST back to a string produces valid, correctly formatted Java every time.

**Why JGit and a separate branch?**
All AI changes are isolated on `AI_COMMENTOR_BRANCH`. If the generated comments are wrong or unwanted, the user can delete the branch and their original code on `master` is completely untouched. It also gives a clean `git diff` showing exactly what the AI changed — every line, every file.

**Why SSE instead of WebSockets?**
Job progress is one-directional — the server pushes status to the client, the client never sends data back. SSE is simpler, built on plain HTTP, works through proxies without configuration, and Spring MVC supports it natively via SseEmitter.

**Why H2 file-based database?**
Zero setup — no database server to install or configure. The file-based mode (`jdbc:h2:file:`) means data persists across restarts unlike in-memory H2. `AUTO_SERVER=TRUE` allows multiple connections simultaneously. Perfect for a development and demo environment.

---

## Project Structure

```
src/main/java/com/example/aicommentor/
├── config/
│   ├── AiConfig.java              # Spring AI ChatClient + system prompt
│   ├── AppConfig.java             # Async executor + Redis template
│   └── RedisProps.java            # Redis connection properties
├── controller/
│   └── MainController.java        # POST /api/comments/, GET /sse/{jobId}
├── dto/
│   ├── JobRequest.java            # { path }
│   ├── JobStatus.java             # QUEUED, PROCESSING, COMPLETED, FAILED...
│   └── JobUpdate.java             # SSE payload
├── event/
│   ├── ProjectEvent.java          # Base interface for all events
│   ├── ProjectJobQueueEvent.java
│   ├── GitEnvPreparedEvent.java
│   ├── MethodDiscoveredEvent.java
│   ├── AiResponseGeneratedEvent.java
│   ├── FileReadyForWriteEvent.java
│   ├── FileProcessedEvent.java
│   └── ProjectJobFailedEvent.java
├── listener/
│   ├── ProjectEventListener.java          # Main pipeline orchestrator
│   └── MethodDiscoveredEventListener.java # Async AI trigger
├── model/
│   ├── ProjectJob.java            # Root job entity
│   ├── JobFile.java               # One per .java file
│   ├── FileMethod.java            # One per method
│   ├── FileMethodCache.java       # Redis entity (method body)
│   └── MethodComment.java         # AI-generated comment
├── repository/
│   ├── ProjectJobRepository.java
│   ├── JobFileRepository.java
│   ├── FileMethodRepository.java
│   ├── MethodCommentRepository.java
│   └── FileMethodCacheRepository.java
├── service/
│   ├── comment/                   # AI generation + comment save
│   ├── connection/                # SSE emitter registry
│   ├── file/                      # Project scanning + file writing
│   ├── filemethod/                # FileMethod CRUD + Redis cache
│   ├── git/                       # JGit branch management
│   ├── jobfile/                   # JobFile CRUD
│   ├── jobUpdate/                 # Completion logic
│   ├── parser/                    # JavaParser integration
│   └── projectjob/                # ProjectJob CRUD
└── utils/
    ├── HashUtils.java             # SHA-256 method signature hashing
    └── JavaParseUtils.java        # JavaParser config + helpers
```

---

## Running the Demo

Before every demo, open three terminals:

```bash
# Terminal 1
redis-server

# Terminal 2
ollama run llama3

# Terminal 3
mvn spring-boot:run
```

Verify Redis before starting:
```bash
redis-cli ping   # should return PONG
```

---

## Contributing

Contributions are welcome.

If you'd like to improve AiCommentor:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/your-feature-name`)
3. Commit your changes (`git commit -m "feat: describe your change"`)
4. Push your branch (`git push origin feature/your-feature-name`)
5. Open a Pull Request

Please ensure all code follows the existing event-driven architecture and coding standards.

---

