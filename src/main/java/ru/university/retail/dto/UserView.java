package ru.university.retail.dto;

import java.util.Set;
import ru.university.retail.model.Role;

public record UserView(Long id, String username, boolean enabled, Set<Role> roles) {}
