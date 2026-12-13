package org.pizzeria.exception;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OrderNotFoundException extends Throwable {

    private final String message;

}
