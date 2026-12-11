package ru.university.retail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retail.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {}
