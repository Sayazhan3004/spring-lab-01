
package kz.iitu.springlab.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Types;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class IsolationTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void readCommittedTest() throws Exception {
        runIsolationExperiment(
                Connection.TRANSACTION_READ_COMMITTED,
                "READ_COMMITTED",
                "150.00"
        );
    }

    @Test
    void repeatableReadTest() throws Exception {
        runIsolationExperiment(
                Connection.TRANSACTION_REPEATABLE_READ,
                "REPEATABLE_READ",
                "100.00"
        );
    }

    private void runIsolationExperiment(
            int isolationLevel,
            String isolationName,
            String expectedSecondRead
    ) throws Exception {

        String ownerName =
                "Isolation-" + UUID.randomUUID();

        Long accountId = createAccount(ownerName);

        try {
            try (Connection tx1 = dataSource.getConnection();
                 Connection tx2 = dataSource.getConnection()) {

                tx1.setTransactionIsolation(isolationLevel);
                tx1.setAutoCommit(false);

                tx2.setAutoCommit(false);

                try {
                    BigDecimal firstRead =
                            readBalance(tx1, accountId);

                    updateBalance(
                            tx2,
                            accountId,
                            new BigDecimal("150.00")
                    );

                    tx2.commit();

                    BigDecimal secondRead =
                            readBalance(tx1, accountId);

                    System.out.println(
                            "========== " + isolationName + " =========="
                    );

                    System.out.println(
                            "Transaction 1, first read: " + firstRead
                    );

                    System.out.println(
                            "Transaction 2 committed: 150.00"
                    );

                    System.out.println(
                            "Transaction 1, second read: " + secondRead
                    );

                    assertEquals(
                            0,
                            firstRead.compareTo(
                                    new BigDecimal("100.00")
                            )
                    );

                    assertEquals(
                            0,
                            secondRead.compareTo(
                                    new BigDecimal(expectedSecondRead)
                            )
                    );

                    tx1.commit();

                } catch (Exception exception) {
                    tx1.rollback();
                    tx2.rollback();
                    throw exception;
                }
            }
        } finally {
            deleteAccount(accountId);
        }
    }

    private Long createAccount(String ownerName)
            throws Exception {

        String sql = """
                INSERT INTO accounts
                (owner_name, balance, version, status)
                VALUES (?, 100.00, 0, 'ACTIVE')
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setString(1, ownerName);
            statement.executeUpdate();

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                assertTrue(keys.next());
                return keys.getLong(1);
            }
        }
    }

    private BigDecimal readBalance(
            Connection connection,
            Long accountId
    ) throws Exception {

        String sql =
                "SELECT balance FROM accounts WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, accountId);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());
                return result.getBigDecimal(1);
            }
        }
    }

    private void updateBalance(
            Connection connection,
            Long accountId,
            BigDecimal balance
    ) throws Exception {

        String sql =
                "UPDATE accounts SET balance = ? WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, balance);
            statement.setLong(2, accountId);

            assertEquals(1, statement.executeUpdate());
        }
    }

    private void deleteAccount(Long accountId)
            throws Exception {

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             "DELETE FROM accounts WHERE id = ?"
                     )) {

            statement.setLong(1, accountId);
            statement.executeUpdate();
        }
    }
}
