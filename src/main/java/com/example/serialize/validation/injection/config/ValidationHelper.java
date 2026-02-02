package com.example.serialize.validation.injection.config;

import jakarta.validation.ConstraintViolation;
import org.hibernate.validator.internal.engine.ConstraintViolationImpl;
import org.hibernate.validator.internal.engine.path.PathImpl;

public final class ValidationHelper {

    private ValidationHelper() {
    }

    public static <T> ConstraintViolation<T> createConstraintViolation(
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
}
