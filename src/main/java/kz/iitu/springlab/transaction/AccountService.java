
package kz.iitu.springlab.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId,
                         BigDecimal amount) {

        Account from = repository.findById(fromId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Sender account not found"));

        Account to = repository.findById(toId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Receiver account not found"));

        from.debit(amount);
        to.credit(amount);

        repository.save(from);
        repository.save(to);
    }

    @Transactional
    public void transferWithFailure(Long fromId, Long toId,
                                    BigDecimal amount) {

        Account from = repository.findById(fromId)
                .orElseThrow();

        repository.findById(toId).orElseThrow();

        from.debit(amount);
        repository.saveAndFlush(from);

        throw new RuntimeException(
                "Simulated failure after debit"
        );
    }

    // Checked exception: commits by default
    @Transactional
    public void checkedExceptionWithoutRollback(
            Long accountId,
            BigDecimal amount
    ) throws Exception {

        Account account = repository.findById(accountId)
                .orElseThrow();

        account.debit(amount);
        repository.saveAndFlush(account);

        throw new Exception(
                "Checked exception without rollbackFor"
        );
    }

    // Checked exception: forces rollback
    @Transactional(rollbackFor = Exception.class)
    public void checkedExceptionWithRollback(
            Long accountId,
            BigDecimal amount
    ) throws Exception {

        Account account = repository.findById(accountId)
                .orElseThrow();

        account.debit(amount);
        repository.saveAndFlush(account);

        throw new Exception(
                "Checked exception with rollbackFor"
        );
    }

    @Transactional(readOnly = true)
    public Account getAccount(Long id) {
        return repository.findById(id)
                .orElseThrow();
    }
}
