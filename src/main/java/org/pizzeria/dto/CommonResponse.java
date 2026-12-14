package org.pizzeria.dto;

public record CommonResponse<T>(int retCode, String message, T data) {
}
