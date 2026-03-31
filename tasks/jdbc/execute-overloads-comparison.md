# execute overloads comparison

## (a) `execute(String query, Object... args)`

This version is simpler to read and easier to use for common inserts and updates.
The caller only passes values, so the utility keeps control over the `PreparedStatement`.
That makes the API safer and more consistent.

Example:

```java
databaseUtils.execute(
    "INSERT INTO raw_messages (raw_data, format) VALUES (?, ?)",
    rawData,
    format
);
```

## (b) `execute(String query, Consumer<PreparedStatement> consumer)`

This version gives more flexibility.
The caller can call special setters, reuse one value multiple times, or choose between `setNull`, `setBigDecimal`, `setTimestamp`, and so on.
The downside is that the caller now deals with JDBC details, so the abstraction is weaker.

Example:

```java
databaseUtils.execute(
    "INSERT INTO transactions (raw_message_id, transaction_ref, amount, currency, status) VALUES (?, ?, ?, ?, ?)",
    stmt -> {
        stmt.setInt(1, rawMessageId);
        stmt.setString(2, ref);
        stmt.setBigDecimal(3, amount);
        stmt.setString(4, currency);
        stmt.setString(5, status);
    }
);
```

## My conclusion

I would use version (a) by default because it is shorter and easier to understand.
I would keep version (b) as an escape hatch for cases where simple `Object... args` is not enough.
So the best practical approach is to support both, but prefer (a) in normal repository code.
