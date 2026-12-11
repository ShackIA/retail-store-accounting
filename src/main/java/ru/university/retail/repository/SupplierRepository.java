package ru.university.retail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.retail.model.Supplier;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {}
