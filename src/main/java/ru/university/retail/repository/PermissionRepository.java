package ru.university.retail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retail.model.Permission;

public interface PermissionRepository extends JpaRepository<Permission, Long> {}
