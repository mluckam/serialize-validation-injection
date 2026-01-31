package com.example.serialize.validation.injection.config;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.extern.jackson.Jacksonized;
import org.hibernate.validator.internal.engine.ConstraintViolationImpl;
import org.hibernate.validator.internal.engine.path.PathImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.annotation.JsonPOJOBuilder;
import tools.jackson.databind.json.JsonMapper;

import java.io.InputStream;
import java.util.Set;
import java.util.stream.Collectors;

class BeanDeserializerModifierWithValidationTest {

    private JsonMapper jsonMapper;

    @BeforeEach
    void setup() {
        jsonMapper = new SerializeConfiguration().getJsonMapper();
    }

    @Nested
    class SerializationTest {

    }

    @Nested
    class DeserializationTest {

        @Test
        void testBeanDeserializationValidation() {
            Person testPerson = new Person("", 'L', null);


            Set<String> expectedViolations = Set.of(
                    getConstraintViolation(
                            "{jakarta.validation.constraints.NotEmpty.message}",
                            "must not be empty",
                            Person.class,
                            testPerson,
                            "firstName"
                    ).toString(),
                    getConstraintViolation(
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
                                .getResourceAsStream("BeanDeserializerModifierWithValidationTest/person.json")) {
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
                    getConstraintViolation(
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
                                .getResourceAsStream("BeanDeserializerModifierWithValidationTest/phoneNumber.json")) {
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

    private record Person(@NotEmpty String firstName,
                          Character middleInitial,
                          @NotEmpty String lastName) {
    }

    private <T> ConstraintViolation<T> getConstraintViolation(
            String messageTemplate,
            String interpolatedMessage,
            Class<T> rootBeanClass,
            T beanInstance,
            String propertyPath) {


        return ConstraintViolationImpl.forBeanValidation(
                messageTemplate,
                null,
                null,
                interpolatedMessage,
                rootBeanClass,
                beanInstance,
                beanInstance,
                null,
                PathImpl.createPathFromString(propertyPath),
                null,
                null);
    }

    @JsonDeserialize(builder = PhoneNumber.Builder.class)
    private static class PhoneNumber {
        @NotEmpty
        private String countryCode;
        @NotEmpty
        private String number;

        private PhoneNumber() {
        }

        public PhoneNumber(PhoneNumber phoneNumber) {
            this.countryCode = phoneNumber.countryCode;
            this.number = phoneNumber.number;
        }

        public static PhoneNumber.Builder builder() {
            return new PhoneNumber.Builder();
        }

        @JsonPOJOBuilder(withPrefix = "")
        private static class Builder {
            private final PhoneNumber phoneNumber = new PhoneNumber();

            public Builder countryCode(String countryCode) {
                phoneNumber.countryCode = countryCode;
                return this;
            }

            public PhoneNumber build() {
                return new PhoneNumber(phoneNumber);
            }
        }
    }
}
