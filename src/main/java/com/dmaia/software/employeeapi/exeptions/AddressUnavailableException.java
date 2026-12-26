package com.dmaia.software.employeeapi.exeptions;

public class AddressUnavailableException extends RuntimeException {

    public AddressUnavailableException(Throwable cause) {
        super("Address unavailable.", cause);
    }
}
