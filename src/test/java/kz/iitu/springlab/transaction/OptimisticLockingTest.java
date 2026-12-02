
package kz.iitu.springlab.transaction;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OptimisticLockingTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private AccountRepository repository;

    @Test
    void optimisticLockConflictTest() {

        Account account = repository.saveAndFlush(
                new Account(
                        "Optimistic Lock Test",
                        new BigDecimal("1000.00")
                )
        );

        Long accountId = account.getId();
        Long initialVersion = account.getVersion();

        EntityManager em1 =
                entityManagerFactory.createEntityManager();

        EntityManager em2 =
                entityManagerFactory.createEntityManager();

        try {
            // Start two independent transactions
            em1.getTransaction().begin();
            em2.getTransaction().begin();

            // Both transactions load the same account
            Account firstCopy =
                    em1.find(Account.class, accountId);

            Account secondCopy =
                    em2.find(Account.class, accountId);

            assertEquals(
                    initialVersion,
                    firstCopy.getVersion()
            );

            assertEquals(
                    initialVersion,
                    secondCopy.getVersion()
            );

            // First transaction modifies the account
            firstCopy.credit(new BigDecimal("100.00"));

            em1.getTransaction().commit();

            System.out.println(
                    "Transaction 1 committed successfully"
            );

            // Second transaction uses stale data
            secondCopy.credit(new BigDecimal("200.00"));

            // The stale update must fail
            assertThrows(
                    RuntimeException.class,
                    () -> {
                        em2.getTransaction().commit();
                    }
            );

            System.out.println(
                    "Transaction 2 rejected: optimistic locking conflict"
            );

        } finally {

            if (em1.getTransaction().isActive()) {
                em1.getTransaction().rollback();
            }

            if (em2.getTransaction().isActive()) {
                em2.getTransaction().rollback();
            }

            em1.close();
            em2.close();
        }

        try {
            // Verify that the first update remains
            Account finalAccount =
                    repository.findById(accountId)
                            .orElseThrow();

            assertEquals(
                    0,
                    finalAccount.getBalance().compareTo(
                            new BigDecimal("1100.00")
                    )
            );

            assertEquals(
                    initialVersion + 1,
                    finalAccount.getVersion()
            );

            System.out.println(
                    "Final balance: "
                            + finalAccount.getBalance()
            );

            System.out.println(
                    "Initial version: " + initialVersion
            );

            System.out.println(
                    "Final version: "
                            + finalAccount.getVersion()
            );

            System.out.println(
                    "Optimistic locking test PASSED"
            );

        } finally {
            repository.deleteById(accountId);
        }
    }
}
