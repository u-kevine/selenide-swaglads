package com.swaglabs.data;

public record InvalidCheckoutCase(String description, CheckoutInfo info, String expectedError) {

    @Override
    public String toString() {
        return description;
    }
}
