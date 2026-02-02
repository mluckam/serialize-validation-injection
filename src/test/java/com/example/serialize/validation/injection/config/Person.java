package com.example.serialize.validation.injection.config;

import jakarta.validation.constraints.NotEmpty;

public record Person(@NotEmpty String firstName,
                     Character middleInitial,
                     @NotEmpty String lastName) {}