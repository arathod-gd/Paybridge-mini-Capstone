package org.paybridge.repository;

import org.h2.tools.RunScript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.paybridge.db.DatabaseUtils;
import org.paybridge.model.RawMessage;
import org.paybridge.model.Transaction;

import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class RepositoryIntegrationTest {
    private static final String URL = "jdbc:h2:mem:repositories;MODE=PostgreSQL;DB_CLOSE_DELAY=-1";

    private DatabaseUtils databaseUtils;
    private RawMessageRepository rawMessageRepository;
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() throws Exception {
        databaseUtils = new DatabaseUtils(() -> java.sql.DriverManager.getConnection(URL, "sa", ""));
        try (var connection = databaseUtils.getConnection();
             Reader reader = new InputStreamReader(
                     RepositoryIntegrationTest.class.getResourceAsStream("/test-init.sql"),
                     StandardCharsets.UTF_8
             )) {
            RunScript.execute(connection, reader);
        }
        rawMessageRepository = new RawMessageRepositoryImpl(databaseUtils);
        transactionRepository = new TransactionRepositoryImpl(databaseUtils);
    }

    @Test
    void saveAndFindRawMessage() {
        RawMessage message = new RawMessage();
        message.setRawData("MTI=0200|11=TRX-3000|4=5.00");
        message.setFormat("ISO8583");

        int id = rawMessageRepository.save(message);
        RawMessage stored = rawMessageRepository.findById(id);

        assertEquals(id, message.getId());
        assertNotNull(stored);
        assertEquals("ISO8583", stored.getFormat());
        assertEquals("MTI=0200|11=TRX-3000|4=5.00", stored.getRawData());
    }

    @Test
    void findRawMessageReturnsNullWhenMissing() {
        assertNull(rawMessageRepository.findById(999));
    }

    @Test
    void findAllRawMessagesReturnsPreloadedRows() {
        List<RawMessage> messages = rawMessageRepository.findAll();

        assertEquals(2, messages.size());
    }

    @Test
    void saveAndFindTransaction() {
        Transaction transaction = new Transaction();
        transaction.setTransactionRef("TRX-4000");
        transaction.setAmount(new BigDecimal("44.10"));
        transaction.setCurrency("USD");
        transaction.setStatus("APPROVED");

        int id = transactionRepository.save(transaction);
        Transaction stored = transactionRepository.findById(id);

        assertEquals(id, transaction.getId());
        assertNotNull(stored);
        assertEquals("TRX-4000", stored.getTransactionRef());
        assertEquals(new BigDecimal("44.10"), stored.getAmount());
        assertNull(stored.getRawMessageId());
    }

    @Test
    void findAllTransactionsReturnsPreloadedRows() {
        List<Transaction> transactions = transactionRepository.findAll();

        assertEquals(2, transactions.size());
    }

    @Test
    void findTransactionsByRawMessageIdReturnsMatchingRows() {
        List<Transaction> transactions = transactionRepository.findByRawMessageId(1);

        assertEquals(1, transactions.size());
        assertEquals("TRX-1001", transactions.get(0).getTransactionRef());
    }
}
