package ru.belov.todolistmanager.exception;

import java.util.NoSuchElementException;

public class StorageFileNotFoundException extends NoSuchElementException {
    public StorageFileNotFoundException(String message) {
        super(message);
    }
}
