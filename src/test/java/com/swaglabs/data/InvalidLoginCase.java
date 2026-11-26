package com.swaglabs.data;

public record InvalidLoginCase(String description, String username, String password, String expectedError) {

    @Override
    public String toString() {
        return description;
    }
}
