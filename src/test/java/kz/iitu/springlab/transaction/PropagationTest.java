
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PropagationTest {

    @Autowired
    private PropagationService propagationService;

    @Autowired
    private AuditLogRepository auditRepository;

    @BeforeEach
    void setUp() {
        auditRepository.deleteAll();
    }

    @Test
    void requiredRollbackTest() {

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> propagationService.testRequired()
        );

        assertEquals(
                "Outer transaction failed: REQUIRED",
                exception.getMessage()
        );

        assertEquals(
                0,
                auditRepository.count(),
                "REQUIRED audit record must be rolled back"
        );

        System.out.println(
                "REQUIRED: outer rollback, audit count = 0"
        );
    }

    @Test
    void requiresNewCommitTest() {

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> propagationService.testRequiresNew()
        );

        assertEquals(
                "Outer transaction failed: REQUIRES_NEW",
                exception.getMessage()
        );

        assertEquals(
                1,
                auditRepository.count(),
                "REQUIRES_NEW audit record must remain"
        );

        assertEquals(
                "Audit record using REQUIRES_NEW",
                auditRepository.findAll().get(0).getMessage()
        );

        System.out.println(
                "REQUIRES_NEW: outer rollback, audit count = 1"
        );
    }
}
