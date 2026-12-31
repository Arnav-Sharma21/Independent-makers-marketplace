package edu.sst.independentmakersmarketplace.exception;

/**
 * Thrown when the service layer detects invalid request data or values.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
