package ru.thendont.model;

public record ProcessingResult(long orderId, boolean accepted, double amount) { }