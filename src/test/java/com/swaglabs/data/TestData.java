package com.swaglabs.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.datafaker.Faker;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class TestData {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private record UsersFile(Map<UserType, User> users, List<InvalidLoginCase> invalidLogins) { }
    private record CheckoutFile(CheckoutInfo customer, List<InvalidCheckoutCase> invalidCheckouts) { }

    private static final UsersFile USERS = read("testdata/users.json", new TypeReference<>() { });
    private static final CheckoutFile CHECKOUT = read("testdata/checkout.json", new TypeReference<>() { });
    private static final List<Product> PRODUCTS = read("testdata/products.json", new TypeReference<>() { });

    private TestData() {
    }

    public static User user(UserType type) {
        return Objects.requireNonNull(USERS.users().get(type), "No user configured for " + type);
    }

    public static List<InvalidLoginCase> invalidLogins()       { return USERS.invalidLogins(); }
    public static CheckoutInfo defaultCustomer()               { return CHECKOUT.customer(); }
    public static List<InvalidCheckoutCase> invalidCheckouts() { return CHECKOUT.invalidCheckouts(); }
    public static List<Product> catalog()                      { return PRODUCTS; }

    public static CheckoutInfo randomCustomer() {
        Faker faker = new Faker();
        return new CheckoutInfo(faker.name().firstName(), faker.name().lastName(), faker.address().zipCode());
    }

    public static Product product(String name) {
        return PRODUCTS.stream().filter(p -> p.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown product: " + name));
    }

    public static BigDecimal totalPrice(List<String> productNames) {
        return productNames.stream().map(n -> product(n).price()).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static <T> T read(String resource, TypeReference<T> type) {
        try (InputStream in = TestData.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Test data file not found: " + resource);
            }
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot parse " + resource, e);
        }
    }
}