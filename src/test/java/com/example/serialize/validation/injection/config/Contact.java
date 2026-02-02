package com.example.serialize.validation.injection.config;

import jakarta.validation.constraints.NotNull;

public record Contact(@NotNull Person person,
                      @NotNull PhoneNumber phoneNumber) {}