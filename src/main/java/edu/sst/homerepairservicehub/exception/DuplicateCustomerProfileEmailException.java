package edu.sst.homerepairservicehub.exception;

public class DuplicateCustomerProfileEmailException extends RuntimeException {

    public DuplicateCustomerProfileEmailException(String email) {
        super("Contact email already in use: " + email);
    }
}
