package org.paybridge.rawiso;

import org.paybridge.model.RawMessage;
import org.paybridge.model.Transaction;
import org.paybridge.repository.RawMessageRepository;
import org.paybridge.repository.RawMessageRepositoryImpl;
import org.paybridge.repository.TransactionRepository;
import org.paybridge.repository.TransactionRepositoryImpl;
import org.paybridge.utils.JsonUtils;

import java.util.Map;

public class RawIso8583Controller {
    private final RawMessageRepository rawMessageRepository = new RawMessageRepositoryImpl();
    private final TransactionRepository transactionRepository = new TransactionRepositoryImpl();
    private final RawIso8583Parser parser = new RawIso8583Parser();
    private final RawIso8583TransactionMapper transactionMapper = new RawIso8583TransactionMapper();

    public RawIso8583Message parse(String rawMessage) {
        return parser.parse(rawMessage);
    }

    public Transaction translateAndPersist(String rawMessage) {
        RawMessage message = new RawMessage();
        message.setRawData(rawMessage);
        message.setFormat("RAW_ISO8583");
        int rawMessageId = rawMessageRepository.save(message);

        RawIso8583Message parsedMessage = parse(rawMessage);
        Transaction transaction = transactionMapper.toTransaction(parsedMessage);
        transaction.setRawMessageId(rawMessageId);
        transactionRepository.save(transaction);
        return transaction;
    }

    public String toJson(Object obj) {
        return JsonUtils.toJson(obj);
    }

    public String fieldsToJson(RawIso8583Message message) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"mti\": ").append(quote(message.getMti())).append(", ");
        sb.append("\"primaryBitmap\": ").append(quote(message.getPrimaryBitmap())).append(", ");
        sb.append("\"secondaryBitmap\": ").append(message.getSecondaryBitmap() == null ? "null" : quote(message.getSecondaryBitmap())).append(", ");
        sb.append("\"fields\": ").append(fieldsMapToJson(message.getFields())).append(", ");
        sb.append("\"trailingData\": ").append(message.getTrailingData().isEmpty() ? "null" : quote(message.getTrailingData())).append(", ");
        sb.append("\"warnings\": ").append(listToJson(message.getWarnings()));
        sb.append("}");
        return sb.toString();
    }

    private String fieldsMapToJson(Map<Integer, String> fields) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean first = true;
        for (Map.Entry<Integer, String> entry : fields.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            sb.append(quote(String.valueOf(entry.getKey()))).append(": ").append(quote(entry.getValue()));
        }
        sb.append("}");
        return sb.toString();
    }

    private String listToJson(Iterable<String> values) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (String value : values) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            sb.append(quote(value));
        }
        sb.append("]");
        return sb.toString();
    }

    private String quote(String value) {
        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }
}
