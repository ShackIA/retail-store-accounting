package ru.university.retail.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record RoleRequest(@NotBlank String title, Set<Long> permissionIds) {}
