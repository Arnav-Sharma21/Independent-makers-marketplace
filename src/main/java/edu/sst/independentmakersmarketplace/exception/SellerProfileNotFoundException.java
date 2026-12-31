package edu.sst.independentmakersmarketplace.exception;

/**
 * Thrown when a requested seller profile or product owner ID does not exist.
 */
public class SellerProfileNotFoundException extends RuntimeException {

    public SellerProfileNotFoundException(String message) {
        super(message);
    }
}
