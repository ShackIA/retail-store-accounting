package ru.university.equiprent.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.university.equiprent.model.Store;
import java.util.List;
public interface StoreRepository extends JpaRepository<Store, Long> {}
