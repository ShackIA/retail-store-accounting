package ru.university.equiprent.dto;
import java.util.Set; import jakarta.validation.constraints.*;
public record UserRequest(@NotBlank String username,@NotBlank String password,String fullName,boolean enabled,@NotEmpty Set<Long> roleIds) {}
