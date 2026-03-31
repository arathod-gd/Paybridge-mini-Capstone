package org.paybridge.controller;

import org.paybridge.model.FieldMapping;
import org.paybridge.model.RawMessage;
import org.paybridge.model.Transaction;
import org.paybridge.parser.Iso8583Parser;
import org.paybridge.repository.RawMessageRepository;
import org.paybridge.repository.RawMessageRepositoryImpl;
import org.paybridge.repository.TransactionRepository;
import org.paybridge.repository.TransactionRepositoryImpl;
import org.paybridge.service.MappingEngine;
import org.paybridge.utils.JsonUtils;

import java.util.List;
import java.util.Map;

public class BridgeController {
    private final Iso8583Parser iso8583Parser = new Iso8583Parser();
    private final MappingEngine mappingEngine = new MappingEngine();
    private final RawMessageRepository rawMessageRepository = new RawMessageRepositoryImpl();
    private final TransactionRepository transactionRepository = new TransactionRepositoryImpl();

    public Transaction translate(String rawMessage, List<FieldMapping> mappings) {
        Map<String, String> fields = iso8583Parser.parse(rawMessage);
        return mappingEngine.map(fields, mappings, Transaction.class);
    }

    public Transaction translateAndPersist(String rawMessage, List<FieldMapping> mappings) {
        RawMessage message = new RawMessage();
        message.setRawData(rawMessage);
        message.setFormat("ISO8583");
        int rawMessageId = rawMessageRepository.save(message);

        Transaction transaction = translate(rawMessage, mappings);
        transaction.setRawMessageId(rawMessageId);
        transactionRepository.save(transaction);
        return transaction;
    }

    public String toJson(Object obj) {
        return JsonUtils.toJson(obj);
    }
}
