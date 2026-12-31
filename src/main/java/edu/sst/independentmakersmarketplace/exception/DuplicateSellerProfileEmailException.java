package edu.sst.independentmakersmarketplace.exception;

/**
 * Thrown when a seller profile contact email conflicts with another existing profile.
 */
public class DuplicateSellerProfileEmailException extends RuntimeException {

    public DuplicateSellerProfileEmailException(String message) {
        super(message);
    }

    public DuplicateSellerProfileEmailException(String message, Throwable cause) {
        super(message, cause);
    }
}
