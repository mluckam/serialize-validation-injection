package com.example.serialize.validation.injection.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class BeanSerializerModifierWithValidationTest {

    private JsonMapper jsonMapper;

    @BeforeEach
    void setup() {
        jsonMapper = new SerializeConfiguration().getJsonMapper();
    }

    @Test
    void testBeanSerializationValidation() {
        Person testPerson = new Person("", 'L', null);

        Set<String> expectedViolations = Set.of(
            ValidationHelper.createConstraintViolation(
                "{jakarta.validation.constraints.NotEmpty.message}",
                "must not be empty",
                Person.class,
                testPerson,
                "firstName"
            ).toString(),
            ValidationHelper.createConstraintViolation(
                "{jakarta.validation.constraints.NotEmpty.message}",
                "must not be empty",
                Person.class,
                testPerson,
                "lastName"
            ).toString()
        );

        ConstraintViolationException constraintViolationException =
            Assertions.assertThrows(ConstraintViolationException.class, () -> {
                String actual = jsonMapper.writeValueAsString(testPerson);
            });

        Set<String> actualViolations =
            constraintViolationException.getConstraintViolations().stream()
                .map(ConstraintViolation::toString)
                .collect(Collectors.toUnmodifiableSet());

        Assertions.assertEquals(expectedViolations, actualViolations);
    }

    @Test
    void testBuilderBasedSerialization() throws IOException {
        final String expected;
        try (InputStream jsonInputStream = Thread.currentThread()
            .getContextClassLoader()
            .getResourceAsStream(
                "models/valid/phoneNumber.json")) {
            expected = new String(Objects
                .requireNonNull(jsonInputStream)
                .readAllBytes()
            );
        }
        PhoneNumber testPhoneNumber = PhoneNumber.builder()
            .countryCode("+1")
            .number("7351857301")
            .build();

        String actual = jsonMapper
            .writerWithDefaultPrettyPrinter()
            .writeValueAsString(testPhoneNumber);

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void testBuilderBasedSerializationValidation() {
        PhoneNumber testPhoneNumber = PhoneNumber.builder()
            .countryCode("1234567890")
            .build();

        Set<String> expectedViolations = Set.of(
            ValidationHelper.createConstraintViolation(
                "{jakarta.validation.constraints.NotEmpty.message}",
                "must not be empty",
                PhoneNumber.class,
                testPhoneNumber,
                "number"
            ).toString()
        );

        ConstraintViolationException constraintViolationException =
            Assertions.assertThrows(ConstraintViolationException.class, () -> {
                jsonMapper.writeValueAsString(testPhoneNumber);
            });

        Set<String> actualViolations =
            constraintViolationException.getConstraintViolations().stream()
                .map(ConstraintViolation::toString)
                .collect(Collectors.toUnmodifiableSet());

        Assertions.assertEquals(expectedViolations, actualViolations);
    }

    @Test
    void testJsonUnwrapped() throws IOException {
        final String expected;
        try (InputStream jsonInputStream = Thread.currentThread()
            .getContextClassLoader()
            .getResourceAsStream(
                "models/valid/contact.json")) {
            expected = new String(Objects
                .requireNonNull(jsonInputStream)
                .readAllBytes()
            );
        }

        Contact testContact = new Contact(
            new Person("Bruce", 'T', "Wayne"),
            PhoneNumber.builder()
                .countryCode("+1")
                .number("7351857301")
                .build()
        );

        String actual = jsonMapper
            .writerWithDefaultPrettyPrinter()
            .writeValueAsString(testContact);

        Assertions.assertEquals(expected, actual);
    }
}
