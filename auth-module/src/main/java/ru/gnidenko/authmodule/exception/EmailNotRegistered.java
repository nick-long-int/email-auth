package ru.gnidenko.authmodule.exception;

public class EmailNotRegistered extends RuntimeException {
  public EmailNotRegistered(String message) {
    super(message);
  }
}
