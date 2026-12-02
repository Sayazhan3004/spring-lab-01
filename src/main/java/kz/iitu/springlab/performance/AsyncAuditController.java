package kz.iitu.springlab.performance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/audit")
public class AsyncAuditController {

    private static final Logger log =
            LoggerFactory.getLogger(AsyncAuditController.class);

    private final AsyncAuditService service;

    public AsyncAuditController(AsyncAuditService service) {
        this.service = service;
    }

    @PostMapping("/sync/{id}")
    public Map<String, Object> sync(@PathVariable long id) {

        long start = System.nanoTime();

        log.info("SYNC CALLER: {}",
                Thread.currentThread().getName());

        service.writeSync(id);

        return result("sync", start);
    }

    @PostMapping("/async/{id}")
    public Map<String, Object> async(@PathVariable long id) {

        long start = System.nanoTime();

        log.info("ASYNC CALLER: {}",
                Thread.currentThread().getName());

        service.writeAsync(id);

        return result("async", start);
    }

    @PostMapping("/self/{id}")
    public Map<String, Object> self(@PathVariable long id) {

        long start = System.nanoTime();

        log.info("SELF CALLER: {}",
                Thread.currentThread().getName());

        service.selfInvocation(id);

        return result("self-invocation", start);
    }

    private Map<String, Object> result(
            String mode, long start) {

        return Map.of(
                "mode", mode,
                "thread", Thread.currentThread().getName(),
                "elapsedMs",
                (System.nanoTime() - start) / 1_000_000
        );
    }
}