# Performance Benchmarks 📊

Detailed performance analysis and comparison of UUID generation strategies in Dev Utils.

## Current: Parallel Streams vs Sequential

### Results Table

Performance comparison on multi-core system (tested with 4-8 core CPUs).

| Task Count | Sequential | Parallel | Winner | Speed Gain | Recommendation |
|------------|-----------|----------|--------|-----------|-----------------|
| 500 | 5.04 ms | 4.87 ms | Sequential | — | Use sequential |
| 5,000 | 13.37 ms | 29.03 ms | Sequential | — | Use sequential |
| 50,000 | 62.33 ms | 156.64 ms | Parallel | 2.5× | Use parallel |
| 500,000 | 449.52 ms | 1,228.59 ms | Parallel | 2.73× | Use parallel |
| 5,000,000 | 4.41 sec | 11.83 sec | Parallel | 2.68× | Use parallel |

### Key Insights

- ⚠️ **Small datasets (< 5,000)**: Sequential is faster due to thread spawn/queueing overhead
- ✅ **Medium datasets (50,000)**: Parallel shows first advantage (2.5×)
- 🚀 **Large datasets (> 500,000)**: Parallel dominates with consistent 2.7× speedup
- **Crossover Point**: ~50,000 tasks (where parallel becomes beneficial)

### Why Parallel is Slow for Small Datasets?

```
Overhead costs:
- ForkJoinPool initialization: ~0.5-1 ms
- Task queuing: ~0.5 ms
- Context switching: ~0.5 ms
- Total overhead: ~1.5-2 ms

For 500 tasks:
- Work time: ~3-4 ms
- Overhead % of total: 30-50% (significant!)

For 500,000 tasks:
- Work time: ~800-900 ms
- Overhead % of total: 0.2-0.3% (negligible!)
```

---

## Planned Comparisons (Roadmap)

### Phase 1: Concurrent Collections (v1.1) ✅

Strategy comparison matrix:

| Strategy | Threads | Pool Type | Memory | Latency | Throughput | Use Case |
|----------|---------|-----------|--------|---------|-----------|----------|
| Sequential | 1 | None | Very Low | Low | Low | Small batches |
| ParallelStream | Variable | ForkJoinPool | Low | Medium | High (50K+) | General purpose |
| ExecutorService | Fixed | ThreadPool | Medium | Medium | Medium | Controlled concurrency |
| Virtual Threads | Unbounded | Virtual | Low | Low | Very High | I/O heavy |
| Structured Concurrency | Managed | Virtual | Low | Low | High | Modern Java 25+ |

**Coming Soon:**
```
ExecutorService Benchmarks:
- Fixed thread pool (2, 4, 8, 16 threads)
- Cached thread pool
- Work stealing pool
- vs ParallelStream ForkJoinPool
```

### Phase 2: Virtual Threads (Java 21+) (v1.2) 🔄

Test lightweight concurrency:
```
Virtual Threads (1000s)
vs
Platform Threads (100s max)
```

**Hypothesis:**
- Virtual Threads: Massive throughput advantage for I/O
- Platform Threads: Better CPU-bound performance
- Hybrid: Best overall performance

### Phase 3: Java 25 Structured Concurrency (v1.3) 🔮

Modern concurrency patterns:
```
Structured Concurrency Benefits:
✓ Automatic resource cleanup
✓ Better error propagation
✓ Scoped values (no thread-locals)
✓ Cancellation tokens
```

### Phase 4: Reactive Streams (v2.0) 

Non-blocking I/O patterns:
```
Project Reactor
vs
RxJava
vs
Coroutines (Kotlin)
```

---

## Test Environment

**Hardware:**
- CPU: Multi-core processor (4-8 cores)
- RAM: 8GB+
- Disk: SSD

**Software:**
- Java: 11+ (21+ for Virtual Threads)
- OS: macOS / Linux / Windows
- GC: G1GC (default)

---

## How to Run Tests

### Manual Benchmark
```bash
# Sequential
time curl "http://localhost:8080/api/v1/uuid/bulk?count=50000&strategy=s"

# Parallel
time curl "http://localhost:8080/api/v1/uuid/bulk?count=50000&strategy=p"
```

### Load Testing (JMeter / wrk)
```bash
# Using wrk
wrk -t4 -c100 -d30s "http://localhost:8080/api/v1/uuid/bulk?count=100000&strategy=p"
```

---

## Performance Analysis

### Speedup Formula (Amdahl's Law)

```
Speedup = 1 / (1 - P + P/N)

Where:
- P = parallelizable fraction (UUID generation ≈ 100%)
- N = number of cores (4-8 typical)

Observed speedup: 2.7× (68% parallel efficiency)
```

---

## Future Utilities 🛠️

Expanding beyond UUID generation:

- [ ] **Hash Generators**: MD5, SHA-256, BCrypt
- [ ] **JSON Utilities**: Schema validation
- [ ] **Date/Time**: Timezone handling
- [ ] **String Utils**: Regex, pattern matching
- [ ] **File Utils**: Fast I/O
- [ ] **Network**: DNS resolution
- [ ] **Encryption**: AES, RSA utilities
- [ ] **Compression**: Gzip, Brotli, Zstd

---

**Status:** 🟢 Actively collecting performance data
