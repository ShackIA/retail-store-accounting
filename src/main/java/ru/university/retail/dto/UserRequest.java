package ru.university.retail.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record UserRequest(
    @NotBlank String username, @NotBlank String password, boolean enabled, Set<Long> roleIds) {}
