package kz.iitu.springlab.performance;

import kz.iitu.springlab.transaction.AuditService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class AsyncAuditService {

    private static final Logger log =
            LoggerFactory.getLogger(AsyncAuditService.class);

    private final AuditService auditService;

    public AsyncAuditService(AuditService auditService) {
        this.auditService = auditService;
    }

    public void writeSync(long id) {

        log.info("AUDIT START: id={}, thread={}",
                id,
                Thread.currentThread().getName());

        try {

            Thread.sleep(2000);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Audit interrupted", e);
        }

        auditService.saveRequiresNew(
                "Lab13 audit: " + id);

        log.info("AUDIT COMPLETE: id={}, thread={}",
                id,
                Thread.currentThread().getName());
    }

    @Async("auditExecutor")
    public CompletableFuture<Void> writeAsync(long id) {

        writeSync(id);

        return CompletableFuture.completedFuture(null);
    }

    public void selfInvocation(long id) {

        this.writeAsync(id);
    }
}