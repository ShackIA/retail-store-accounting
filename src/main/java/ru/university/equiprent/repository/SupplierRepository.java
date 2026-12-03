package ru.university.equiprent.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.equiprent.model.Supplier;
import java.util.List;
public interface SupplierRepository extends JpaRepository<Supplier, Long> {}
