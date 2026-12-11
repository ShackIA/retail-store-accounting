package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import ru.university.retail.model.Store;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.service.ReferenceDataService;

class StoreControllerTest {
  @Test
  void supportsListGetCreateUpdateAndDelete() {
    StoreRepository repo = mock(StoreRepository.class);
    StoreController controller =
        new StoreController(
            new ReferenceDataService(
                mock(CategoryRepository.class), mock(SupplierRepository.class), repo));
    Store existing = new Store();
    existing.setId(1L);
    existing.setAddress("Store 1");
    when(repo.findAll()).thenReturn(List.of(existing));
    when(repo.findById(1L)).thenReturn(Optional.of(existing));
    when(repo.save(any(Store.class))).thenAnswer(call -> call.getArgument(0));
    assertThat(controller.all()).containsExactly(existing);
    assertThat(controller.get(1L)).isSameAs(existing);
    Store created = new Store();
    created.setAddress("Store 2");
    assertThat(controller.create(created).getAddress()).isEqualTo("Store 2");
    Store updated = new Store();
    updated.setAddress("Updated");
    assertThat(controller.update(1L, updated).getId()).isEqualTo(1L);
    controller.delete(1L);
    verify(repo).delete(existing);
  }
}
