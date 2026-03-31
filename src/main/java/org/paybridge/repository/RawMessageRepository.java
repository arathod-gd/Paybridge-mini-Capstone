package org.paybridge.repository;

import org.paybridge.model.RawMessage;

import java.util.List;

public interface RawMessageRepository {
    int save(RawMessage message);
    RawMessage findById(int id);
    List<RawMessage> findAll();
    boolean update(RawMessage message);
    boolean deleteById(int id);
}
