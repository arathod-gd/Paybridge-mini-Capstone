package org.paybridge;

import org.paybridge.controller.BridgeController;
import org.paybridge.model.FieldMapping;
import org.paybridge.model.RawMessage;
import org.paybridge.model.Transaction;
import org.paybridge.repository.RawMessageRepository;
import org.paybridge.repository.RawMessageRepositoryImpl;
import org.paybridge.repository.TransactionRepository;
import org.paybridge.repository.TransactionRepositoryImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final List<FieldMapping> DEFAULT_MAPPINGS = List.of(
            new FieldMapping("11", "transactionRef", "STRING"),
            new FieldMapping("4", "amount", "DECIMAL"),
            new FieldMapping("49", "currency", "STRING"),
            new FieldMapping("39", "status", "STRING")
    );

    public static void main(String[] args) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            runTranslateFlow(args[0]);
            return;
        }

        runConsoleMenu();
    }

    private static void runTranslateFlow(String rawIsoMessage) {
        BridgeController controller = new BridgeController();
        Transaction transaction = controller.translateAndPersist(rawIsoMessage, DEFAULT_MAPPINGS);

        System.out.println("JSON Payload:");
        System.out.println(controller.toJson(transaction));
    }

    private static void runConsoleMenu() {
        Scanner scanner = new Scanner(System.in);
        BridgeController controller = new BridgeController();
        RawMessageRepository rawMessageRepository = new RawMessageRepositoryImpl();
        TransactionRepository transactionRepository = new TransactionRepositoryImpl();

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Enter raw ISO-style message: ");
                        String rawMessage = scanner.nextLine().trim();
                        Transaction transaction = controller.translateAndPersist(rawMessage, DEFAULT_MAPPINGS);
                        System.out.println("Saved transaction:");
                        System.out.println(controller.toJson(transaction));
                    }
                    case "2" -> rawMessageRepository.findAll().forEach(Main::printRawMessage);
                    case "3" -> transactionRepository.findAll().forEach(Main::printTransaction);
                    case "4" -> createTransaction(scanner, transactionRepository);
                    case "5" -> updateTransaction(scanner, transactionRepository);
                    case "6" -> deleteTransaction(scanner, transactionRepository);
                    case "0" -> {
                        System.out.println("Exiting.");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("PayBridge Console");
        System.out.println("1. Translate ISO message and save");
        System.out.println("2. List raw messages");
        System.out.println("3. List transactions");
        System.out.println("4. Create transaction");
        System.out.println("5. Update transaction");
        System.out.println("6. Delete transaction");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void createTransaction(Scanner scanner, TransactionRepository repository) {
        Transaction transaction = new Transaction();
        transaction.setRawMessageId(readOptionalInt(scanner, "Raw message id (blank for null): "));
        System.out.print("Transaction ref: ");
        transaction.setTransactionRef(scanner.nextLine().trim());
        transaction.setAmount(readOptionalDecimal(scanner, "Amount (blank for null): "));
        System.out.print("Currency: ");
        transaction.setCurrency(emptyToNull(scanner.nextLine().trim()));
        System.out.print("Status: ");
        transaction.setStatus(emptyToNull(scanner.nextLine().trim()));
        int id = repository.save(transaction);
        System.out.println("Transaction created with id " + id);
    }

    private static void updateTransaction(Scanner scanner, TransactionRepository repository) {
        int id = readInt(scanner, "Transaction id: ");
        Transaction transaction = repository.findById(id);
        if (transaction == null) {
            System.out.println("Transaction not found.");
            return;
        }

        String currentRawMessageId = transaction.getRawMessageId() == null ? "" : transaction.getRawMessageId().toString();
        System.out.print("New raw message id [" + currentRawMessageId + "]: ");
        String rawMessageIdInput = scanner.nextLine().trim();
        if (!rawMessageIdInput.isEmpty()) {
            transaction.setRawMessageId(Integer.parseInt(rawMessageIdInput));
        }

        System.out.print("New transaction ref [" + nullToEmpty(transaction.getTransactionRef()) + "]: ");
        String transactionRef = scanner.nextLine().trim();
        if (!transactionRef.isEmpty()) {
            transaction.setTransactionRef(transactionRef);
        }

        String currentAmount = transaction.getAmount() == null ? "" : transaction.getAmount().toPlainString();
        System.out.print("New amount [" + currentAmount + "]: ");
        String amountInput = scanner.nextLine().trim();
        if (!amountInput.isEmpty()) {
            transaction.setAmount(new BigDecimal(amountInput));
        }

        System.out.print("New currency [" + nullToEmpty(transaction.getCurrency()) + "]: ");
        String currency = scanner.nextLine().trim();
        if (!currency.isEmpty()) {
            transaction.setCurrency(currency);
        }

        System.out.print("New status [" + nullToEmpty(transaction.getStatus()) + "]: ");
        String status = scanner.nextLine().trim();
        if (!status.isEmpty()) {
            transaction.setStatus(status);
        }

        boolean updated = repository.update(transaction);
        System.out.println(updated ? "Transaction updated." : "Transaction not updated.");
    }

    private static void deleteTransaction(Scanner scanner, TransactionRepository repository) {
        int id = readInt(scanner, "Transaction id: ");
        boolean deleted = repository.deleteById(id);
        System.out.println(deleted ? "Transaction deleted." : "Transaction not found.");
    }

    private static int readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static Integer readOptionalInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? null : Integer.parseInt(value);
    }

    private static BigDecimal readOptionalDecimal(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String value = scanner.nextLine().trim();
        return value.isEmpty() ? null : new BigDecimal(value);
    }

    private static String emptyToNull(String value) {
        return value.isEmpty() ? null : value;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static void printRawMessage(RawMessage message) {
        System.out.println("RawMessage{id=" + message.getId()
                + ", rawData='" + message.getRawData() + '\''
                + ", format='" + message.getFormat() + '\''
                + ", receivedAt=" + message.getReceivedAt() + "}");
    }

    private static void printTransaction(Transaction transaction) {
        System.out.println("Transaction{id=" + transaction.getId()
                + ", rawMessageId=" + transaction.getRawMessageId()
                + ", transactionRef='" + transaction.getTransactionRef() + '\''
                + ", amount=" + transaction.getAmount()
                + ", currency='" + transaction.getCurrency() + '\''
                + ", status='" + transaction.getStatus() + '\''
                + ", createdAt=" + transaction.getCreatedAt() + "}");
    }
}
