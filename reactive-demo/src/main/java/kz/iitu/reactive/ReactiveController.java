package kz.iitu.reactive;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.Map;

@RestController
public class ReactiveController {

    private static final long DELAY = 300;

    @GetMapping("/api/blocking")
    public Mono<Map<String, Object>> blocking() {

        return Mono.fromCallable(() -> {

            Thread.sleep(DELAY);

            return response("blocking");
        });
    }

    @GetMapping("/api/nonblocking")
    public Mono<Map<String, Object>> nonblocking() {

        return Mono.delay(Duration.ofMillis(DELAY))
                .map(value -> response("nonblocking"));
    }

    @GetMapping("/api/bounded-elastic")
    public Mono<Map<String, Object>> boundedElastic() {

        return Mono.fromCallable(() -> {

            Thread.sleep(DELAY);

            return response("bounded-elastic");

        }).subscribeOn(Schedulers.boundedElastic());
    }

    private Map<String, Object> response(String mode) {

        return Map.of(
                "ok", true,
                "mode", mode,
                "delayMs", DELAY,
                "thread", Thread.currentThread().getName()
        );
    }
}
