package org.pizzeria.exception;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class InvalidOrderStateException extends Throwable {
    private final String message;
}
