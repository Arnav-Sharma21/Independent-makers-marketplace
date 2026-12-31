package edu.sst.independentmakersmarketplace.exception;

/**
 * Thrown when a requested product listing ID does not exist.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(String message) {
        super(message);
    }
}
