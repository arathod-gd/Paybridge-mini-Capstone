package org.paybridge.parser;

public interface Parser<T> {
    T parse(String input);
}
