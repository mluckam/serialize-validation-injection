package com.example.serialize.validation.injection.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.io.InputStream;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class BeanDeserializerModifierWithValidationTest {

    private JsonMapper jsonMapper;

    @BeforeEach
    void setup() {
        jsonMapper = new SerializeConfiguration().getJsonMapper();
    }


    @Test
    void testBeanDeserializationValidation() {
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
                try (InputStream jsonInputStream = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream(
                        "models/invalid/person.json")) {
                    jsonMapper.readValue(jsonInputStream, Person.class);
                }
            });

        Set<String> actualViolations =
            constraintViolationException.getConstraintViolations().stream()
                .map(ConstraintViolation::toString)
                .collect(Collectors.toUnmodifiableSet());

        Assertions.assertEquals(expectedViolations, actualViolations);
    }

    @Test
    void testBuilderBasedDeserializationValidation() {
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
                try (InputStream jsonInputStream = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream(
                        "models/invalid/phoneNumber.json")) {
                    jsonMapper.readValue(jsonInputStream, PhoneNumber.class);
                }
            });

        Set<String> actualViolations =
            constraintViolationException.getConstraintViolations().stream()
                .map(ConstraintViolation::toString)
                .collect(Collectors.toUnmodifiableSet());

        Assertions.assertEquals(expectedViolations, actualViolations);
    }
}
