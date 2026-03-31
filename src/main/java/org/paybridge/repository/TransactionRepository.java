package org.paybridge.repository;

import org.paybridge.model.Transaction;

import java.util.List;

public interface TransactionRepository {
    int save(Transaction transaction);
    Transaction findById(int id);
    List<Transaction> findAll();
    List<Transaction> findByRawMessageId(int rawMessageId);
    boolean update(Transaction transaction);
    boolean deleteById(int id);
}
