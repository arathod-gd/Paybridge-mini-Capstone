package org.paybridge.rawiso;

import org.paybridge.model.Transaction;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class RawIso8583Main {
    public static void main(String[] args) {
        String rawMessage = readInput(args);
        RawIso8583Controller controller = new RawIso8583Controller();

        RawIso8583Message parsedMessage = controller.parse(rawMessage);
        Transaction transaction = controller.translateAndPersist(rawMessage);

        System.out.println("Parsed ISO8583:");
        System.out.println(controller.fieldsToJson(parsedMessage));
        System.out.println("JSON Payload:");
        System.out.println(controller.toJson(transaction));
    }

    private static String readInput(String[] args) {
        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return args[0].trim();
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line = reader.readLine();
            if (line != null && !line.isBlank()) {
                return line.trim();
            }
        } catch (IOException ignored) {
        }

        return "0200F238000108A18000161234567890123456000000000100000003271234561234567890";
    }
}
