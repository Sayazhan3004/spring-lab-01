
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AccountServiceTest {

    @Autowired
    private AccountService service;

    @Autowired
    private AccountRepository repository;

    private Long aliceId;
    private Long bobId;

    @BeforeEach
    void setUp() {
        Account alice = repository.findByOwnerName("Alice")
                .orElseThrow();

        Account bob = repository.findByOwnerName("Bob")
                .orElseThrow();

        aliceId = alice.getId();
        bobId = bob.getId();

        resetBalance(alice, new BigDecimal("1000.00"));
        resetBalance(bob, new BigDecimal("500.00"));
    }

    private void resetBalance(Account account, BigDecimal target) {
        BigDecimal difference =
                target.subtract(account.getBalance());

        if (difference.signum() > 0) {
            account.credit(difference);
        } else if (difference.signum() < 0) {
            account.debit(difference.negate());
        }

        repository.saveAndFlush(account);
    }

    @Test
    void successfulTransfer() {
        service.transfer(
                aliceId,
                bobId,
                new BigDecimal("100.00")
        );

        assertBalance(aliceId, "900.00");
        assertBalance(bobId, "600.00");
    }

    @Test
    void insufficientFundsRollback() {
        assertThrows(
                IllegalStateException.class,
                () -> service.transfer(
                        aliceId,
                        bobId,
                        new BigDecimal("2000.00"))
        );

        assertBalance(aliceId, "1000.00");
        assertBalance(bobId, "500.00");
    }

    @Test
    void runtimeExceptionRollback() {
        assertThrows(
                RuntimeException.class,
                () -> service.transferWithFailure(
                        aliceId,
                        bobId,
                        new BigDecimal("100.00"))
        );

        assertBalance(aliceId, "1000.00");
        assertBalance(bobId, "500.00");
    }

    private void assertBalance(Long accountId, String expected) {
        BigDecimal actual =
                service.getAccount(accountId).getBalance();

        assertEquals(
                0,
                actual.compareTo(new BigDecimal(expected))
        );
    }
}
