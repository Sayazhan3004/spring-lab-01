\# Laboratory Work 13 — Spring Performance



\*\*Student:\*\* Sayazhan Tileukozha  

\*\*Group:\*\* 2410 IS  

\*\*Variant:\*\* 4  

\*\*Branch:\*\* lab13



\## Task 1 — Redis Cache



\- Redis installed using Ubuntu WSL2.

\- Redis host: 127.0.0.1.

\- Redis port: 6379.

\- Cache TTL: 600 seconds.

\- Cache key: authors::1.

\- Observed TTL values: 545 and 414 seconds.

\- Author update successfully invalidated the cached value.

\- Redis EXISTS returned 0 after the update.

\- The next GET request returned Joshua Bloch Updated.

\- New TTL: 595 seconds.



\## Task 2 — Asynchronous Execution



| Mode | Response time |

|---|---:|

| Synchronous | 2072 ms |

| Asynchronous | 17 ms |

| Self-invocation | 2006 ms |



The asynchronous audit operation completed on the async-1 thread.



Self-invocation bypassed the Spring asynchronous proxy and executed synchronously.



\## Task 3 — Scheduled Job



The popular books job executed automatically every 10 minutes.



Execution timestamps:



\- 00:58:10.989

\- 01:08:11.008



The /api/popular-books endpoint returned HTTP 200 and three books.



\## Task 4 — Platform and Virtual Threads



Benchmark tool: ApacheBench 2.3.



Parameters:



\- Delay: 300 ms.

\- Concurrency: 150.

\- Total requests: 1500.



| Metric | Platform | Virtual |

|---|---:|---:|

| Requests/sec | 32.75 | 348.36 |

| Mean latency | 4333 ms | 382 ms |

| P95 | 4563 ms | 498 ms |

| Total time | 45.797 s | 4.306 s |

| Failed requests | 0 | 0 |



Virtual Threads increased throughput approximately 10.64 times and reduced P95 latency by 89.1%.



The endpoint returned virtual=true, confirming Virtual Threads execution.



\## Task 5 — Spring WebFlux



A separate reactive-demo application was created using Spring Boot, Reactor and Netty on port 8081.



All three endpoints returned HTTP 200.



| Metric | Blocking | Non-blocking | BoundedElastic |

|---|---:|---:|---:|

| Requests/sec | 25.39 | 347.94 | 217.41 |

| Mean latency | 5573 ms | 372 ms | 583 ms |

| P95 | 6042 ms | 458 ms | 940 ms |

| Total time | 59.088 s | 4.311 s | 6.899 s |

| Failed requests | 0 | 0 | 0 |



Non-blocking execution achieved approximately 13.70 times higher throughput than blocking execution.



\## Conclusion



Redis caching, asynchronous execution, scheduled tasks, Virtual Threads and reactive programming were implemented and experimentally evaluated.



All five load benchmark runs completed 1500 requests each, with zero reported failed requests.



Virtual Threads and non-blocking WebFlux demonstrated significant performance improvements under concurrent workloads.

