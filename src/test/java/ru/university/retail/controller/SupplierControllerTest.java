package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.service.ReferenceDataService;

class SupplierControllerTest {
  @Test
  void supportsListGetCreateUpdateAndDelete() {
    SupplierRepository repo = mock(SupplierRepository.class);
    SupplierController controller =
        new SupplierController(
            new ReferenceDataService(
                mock(CategoryRepository.class), repo, mock(StoreRepository.class)));
    Supplier existing = new Supplier();
    existing.setId(1L);
    existing.setName("Supplier");
    when(repo.findAll()).thenReturn(List.of(existing));
    when(repo.findById(1L)).thenReturn(Optional.of(existing));
    when(repo.save(any(Supplier.class))).thenAnswer(call -> call.getArgument(0));
    assertThat(controller.all()).containsExactly(existing);
    assertThat(controller.get(1L)).isSameAs(existing);
    Supplier created = new Supplier();
    created.setName("New supplier");
    assertThat(controller.create(created).getName()).isEqualTo("New supplier");
    Supplier updated = new Supplier();
    updated.setName("Updated");
    assertThat(controller.update(1L, updated).getId()).isEqualTo(1L);
    controller.delete(1L);
    verify(repo).delete(existing);
  }
}
