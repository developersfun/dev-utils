# Dev Utils 🚀

A Spring Boot utility application for testing and benchmarking various Java concurrency and performance optimization techniques.

## Overview

**Dev Utils** is a developer toolbox that provides:
- ✅ UUID generation (RFC 4122 v4 compliant)
- ⚙️ Parallel vs Sequential stream performance comparisons
- 📊 Benchmarking framework for testing concurrency strategies
- 🔬 Experimental testing ground for Java features (Virtual Threads, ExecutorService, etc.)

## Features

### 1. UUID Generator (`/api/v1/uuid`)

Generate cryptographically secure random UUIDs (RFC 4122 version 4).

**Endpoint:**
```bash
GET /api/v1/uuid
```

**Response:**
```json
"550e8400-e29b-41d4-a716-446655440000"
```

### 2. Bulk UUID Generation with Strategy (`/api/v1/uuid/bulk`)

Generate multiple UUIDs using different concurrency strategies.

**Endpoint:**
```bash
GET /api/v1/uuid/bulk?count=1000&strategy=s
```

**Parameters:**
- `count` (required, int): Number of UUIDs to generate (default: 100, max: 5,000,000)
- `strategy` (required, string):
  - `s` for `sequential`: Single-threaded generation (baseline)
  - `p` for `parallel`: Java Streams parallel mode (ForkJoinPool)

**Response:**
```json
[
  "550e8400-e29b-41d4-a716-446655440000",
  "f47ac10b-58cc-4372-a567-0e02b2c3d479",
  ...
]
```

---

## Performance Benchmarks

### Parallel Streams vs Sequential

Performance comparison of UUID generation using Java Streams API on a multi-core system.

| Tasks | Sequential | Parallel | Winner | Speed Gain |
|-------|-----------|----------|--------|-----------|
| 500 | 5.04 ms | 4.87 ms | Sequential | — |
| 5,000 | 13.37 ms | 29.03 ms | Sequential | — |
| 50,000 | 62.33 ms | 156.64 ms | Parallel | 2.5× |
| 500,000 | 449.52 ms | 1228.59 ms | Parallel | 2.73× |
| 5,000,000 | 4.41 sec | 11.83 sec | Parallel | 2.68× |

**Key Insights:**
- **Small datasets (< 5,000)**: Sequential is faster due to thread spawn overhead
- **Medium datasets (50,000 - 500,000)**: Parallel begins to show advantage
- **Large datasets (> 1,000,000)**: Parallel dominates, achieving 2.5-2.7× speedup

**Optimal Use Cases:**
- **Use Sequential**: When generating < 5,000 UUIDs
- **Use Parallel**: When generating > 50,000 UUIDs on multi-core systems

---

## Planned Comparisons

We're expanding the benchmarking suite to include:

### Coming Soon 

- [ ] **ParallelStream** vs **ExecutorService** (ThreadPool management)
  - Fixed thread pools vs dynamic ForkJoinPool
  - Custom vs default thread counts
  - Queue vs work-stealing vs blocking queue

- [ ] **Virtual Threads** (Java 21+) Comparison
  - Virtual Threads vs Platform Threads
  - Unbounded thread creation efficiency
  - I/O-bound vs CPU-bound workloads

- [ ] **Java 25 Virtual Threads (Structured Concurrency)**
  - Scoped values and thread-local alternatives
  - Cancellation and timeout handling
  - Resource management patterns

- [ ] **Reactive Streams** (Project Reactor / RxJava)
  - Non-blocking I/O patterns
  - Backpressure handling
  - Memory efficiency

### Future Utilities 

- [ ] **JSON Utilities**: JSON schema validation, transformation
- [ ] **Date/Time Utilities**: Timezone handling, format conversion
- [ ] **Hash Generators**: MD5, SHA-256, BCrypt comparison
- [ ] **Data Compression**: Gzip, Brotli, Zstd benchmarks
- [ ] **Encryption Utilities**: AES, RSA performance tests
- [ ] **String Utilities**: Regex, text search, pattern matching
- [ ] **Network Utilities**: DNS resolution, connectivity tests
- [ ] **File Utilities**: Fast file operations, chunked reading

---

## How UUID Generation Works

### Step 1: Generate Random Bytes
```
16 random bytes from SecureRandom
```

### Step 2: Set Version Bits (Byte 6)
```
Clear high nibble: randomBytes[6] &= 0x0f
Set version 4:     randomBytes[6] |= 0x40
Result: byte 6 = 0x4X (where X = random low nibble)
```

### Step 3: Set Variant Bits (Byte 8)
```
Clear top 2 bits:  randomBytes[8] &= 0x3f
Set variant 10:    randomBytes[8] |= 0x80
Result: byte 8 = 10xxxxxx (RFC 4122 variant)
```

### Step 4: Format to String
```
Bytes:  [00][01][02][03][04][05][06][07][08][09][10][11][12][13][14][15]
Format: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
Example: 550e8400-e29b-41d4-a716-446655440000
         ^^^^^^^^-^^^^-^^^^-^^^^-^^^^^^^^^^^^
         Group1  -Grp2-Grp3-Grp4-Group5
```

---

## Project Structure

```
dev-utils/
├── src/
│   ├── main/
│   │   ├── java/com/tdf/devutils/
│   │   │   ├── DevUtilsApplication.java      # Spring Boot entry point
│   │   │   ├── controller/
│   │   │   │   └── UUIDController.java       # REST endpoints
│   │   │   └── service/
│   │   │       └── UUIDService.java          # Business logic
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/tdf/devutils/
│           ├── DevUtilsApplicationTests.java
│           └── service/
│               └── UUIDServiceTest.java
├── build.gradle                              # Gradle build config
├── README.md                                 # This file
└── .git/                                     # Version control
```

---

## Getting Started

### Prerequisites
- Java 11+
- Gradle 9.3+

### Build
```bash
./gradlew build
```

### Run Tests
```bash
./gradlew test
```

### Run Application
```bash
./gradlew bootRun
```

Default: `http://localhost:8080`

---

## API Examples

### Generate Single UUID
```bash
curl http://localhost:8080/api/v1/uuid
```
**Output:**
```
"550e8400-e29b-41d4-a716-446655440000"
```

### Generate 100 UUIDs (Sequential)
```bash
curl "http://localhost:8080/api/v1/uuid/bulk?count=100&strategy=s"
```
**Console Output:**
```
100 Sequential Start: 2026-03-05T10:30:45.123Z
100 Sequential End: 2026-03-05T10:30:45.135Z
(took ~12 ms)
```

### Generate 500,000 UUIDs (Parallel)
```bash
curl "http://localhost:8080/api/v1/uuid/bulk?count=500000&strategy=p"
```
**Console Output:**
```
500000 Parallel Start: 2026-03-05T10:30:45.123Z
500000 Parallel End: 2026-03-05T10:30:46.352Z
(took ~1.2 seconds)
```

---

## Performance Testing Tips

### Local Benchmarking

Use `curl` with timing:
```bash
time curl "http://localhost:8080/api/v1/uuid/bulk?count=50000&strategy=s"
time curl "http://localhost:8080/api/v1/uuid/bulk?count=50000&strategy=p"
```

### Load Testing

Use `Apache JMeter` or `wrk`:
```bash
# Using wrk (4 threads, 100 connections, 30 second test)
wrk -t4 -c100 -d30s "http://localhost:8080/api/v1/uuid/bulk?count=1000&strategy=p"
```

### Memory Profiling

```bash
# Monitor heap usage with JConsole
jconsole
```

---

## Dependencies

- **Spring Boot 3.x** - Web framework
- **Lombok** - Reduce boilerplate
- **JUnit 5** - Testing framework
- **Gradle 9.3** - Build tool

---

## Contributing

To add a new utility:

1. Create a new service: `src/main/java/com/tdf/devutils/service/YourUtilService.java`
2. Create a controller: `src/main/java/com/tdf/devutils/controller/YourUtilController.java`
3. Add tests: `src/test/java/com/tdf/devutils/service/YourUtilServiceTest.java`
4. Update this README with new benchmarks/features
5. Commit: `git add . && git commit -m "feat: Add YourUtil with benchmarks"`

---

## Future Roadmap

**v1.1** (Coming Soon)
- [ ] ExecutorService benchmarks
- [ ] Virtual Threads (Java 21) support
- [ ] Metrics collection with Micrometer

**v1.2**
- [ ] Hash generation utilities
- [ ] Encryption/Decryption tools
- [ ] Data compression utilities

**v2.0**
- [ ] Web UI dashboard for benchmarks
- [ ] Database (H2/PostgreSQL) for storing results
- [ ] GraphQL API support
- [ ] Docker containerization

---

## License

MIT License - See LICENSE file for details

---

## Author

**Neeraj Suthar**  
Repository: [dev-utils](https://github.com/developersfun/dev-utils)
---

## Troubleshooting

### Application won't start
```bash
./gradlew clean bootRun
```

### Port 7098 already in use
```bash
# Change port in application.properties
server.port=8081
```

### Tests failing
```bash
./gradlew test --info
```

---

**Last Updated:** March 5, 2026  
**Status:** ✅ Active Development

