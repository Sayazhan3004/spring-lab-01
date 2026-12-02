package kz.iitu.springlab.performance;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class SlowController {

    @GetMapping("/api/slow")
    public Map<String, Object> slow()
            throws InterruptedException {

        Thread.sleep(300);

        return Map.of(
                "ok", true,
                "delayMs", 300,
                "virtual",
                Thread.currentThread().isVirtual(),
                "thread",
                Thread.currentThread().toString()
        );
    }
}