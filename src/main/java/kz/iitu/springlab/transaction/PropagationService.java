
package kz.iitu.springlab.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PropagationService {

    private final AuditService auditService;

    public PropagationService(AuditService auditService) {
        this.auditService = auditService;
    }

    @Transactional
    public void testRequired() {
        auditService.saveRequired(
                "Audit record using REQUIRED"
        );

        throw new RuntimeException(
                "Outer transaction failed: REQUIRED"
        );
    }

    @Transactional
    public void testRequiresNew() {
        auditService.saveRequiresNew(
                "Audit record using REQUIRES_NEW"
        );

        throw new RuntimeException(
                "Outer transaction failed: REQUIRES_NEW"
        );
    }
}
