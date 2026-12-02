
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CheckedExceptionTest {

    @Autowired
    private AccountService service;

    @Autowired
    private AccountRepository repository;

    @Test
    void checkedExceptionCommitsByDefault() {

        Account account = repository.saveAndFlush(
                new Account(
                        "Checked-" + UUID.randomUUID(),
                        new BigDecimal("1000.00")
                )
        );

        Long id = account.getId();

        try {
            assertThrows(
                    Exception.class,
                    () -> service.checkedExceptionWithoutRollback(
                            id,
                            new BigDecimal("100.00")
                    )
            );

            assertBalance(id, "900.00");

            System.out.println(
                    "Checked exception without rollbackFor: COMMIT"
            );

        } finally {
            repository.deleteById(id);
        }
    }

    @Test
    void rollbackForRollsBackCheckedException() {

        Account account = repository.saveAndFlush(
                new Account(
                        "Rollback-" + UUID.randomUUID(),
                        new BigDecimal("1000.00")
                )
        );

        Long id = account.getId();

        try {
            assertThrows(
                    Exception.class,
                    () -> service.checkedExceptionWithRollback(
                            id,
                            new BigDecimal("100.00")
                    )
            );

            assertBalance(id, "1000.00");

            System.out.println(
                    "Checked exception with rollbackFor: ROLLBACK"
            );

        } finally {
            repository.deleteById(id);
        }
    }

    private void assertBalance(Long id, String expected) {

        BigDecimal actual =
                service.getAccount(id).getBalance();

        assertEquals(
                0,
                actual.compareTo(new BigDecimal(expected))
        );
    }
}
