# PayBridge

PayBridge is a payment gateway bridge that translates legacy ISO-8583 style messages into modern JSON payloads. It also supports parsing flat-file bank data into Java objects using reflection and generics.

## Run

Build:

```bash
mvn -q -DskipTests package
```

ISO-8583-style input via args:

```bash
java -cp target/classes org.paybridge.Main "MTI=0200|2=4761739001010010|4=2500.75|49=USD|11=TRX-993822|39=APPROVED"
```

Expected output:

```json
{"id": 0, "rawMessageId": null, "transactionRef": "TRX-993822", "amount": 2500.75, "currency": "USD", "status": "APPROVED", "createdAt": null}
```

## Input Formats

ISO-8583-style input (key=value pairs delimited by `|`):

```
MTI=0200|2=4761739001010010|4=2500.75|49=USD|11=TRX-993822|39=APPROVED
```

Flat file input (positional values delimited by a character like `|` or `,`):

```
TRX-993822|2500.75|USD|APPROVED
```

Example field order for the flat file:

```
transactionRef,amount,currency,status
```

## Database

Set these environment variables to connect to PostgreSQL:

```
PAYBRIDGE_DB_URL=jdbc:postgresql://localhost:5432/paybridge
PAYBRIDGE_DB_USER=postgres
PAYBRIDGE_DB_PASSWORD=postgres
```

The app inserts the raw message into `raw_messages` and the mapped transaction into `transactions`.

## Relational Model Task

Artifacts for the relational model design task are in `tasks/relational-model/`.
