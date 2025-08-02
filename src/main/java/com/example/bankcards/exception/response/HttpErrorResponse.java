package com.example.bankcards.exception.response;

public record HttpErrorResponse(int code, String type, String message) {
}
