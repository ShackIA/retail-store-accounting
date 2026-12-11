package ru.university.retail.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import ru.university.retail.model.Category;
import ru.university.retail.repository.CategoryRepository;
import ru.university.retail.repository.StoreRepository;
import ru.university.retail.repository.SupplierRepository;
import ru.university.retail.service.ReferenceDataService;

class CategoryControllerTest {
  @Test
  void supportsListGetCreateUpdateAndDelete() {
    CategoryRepository repo = mock(CategoryRepository.class);
    CategoryController controller =
        new CategoryController(
            new ReferenceDataService(
                repo, mock(SupplierRepository.class), mock(StoreRepository.class)));
    Category existing = new Category();
    existing.setId(1L);
    existing.setName("Electronics");
    when(repo.findAll()).thenReturn(List.of(existing));
    when(repo.findById(1L)).thenReturn(Optional.of(existing));
    when(repo.save(any(Category.class))).thenAnswer(call -> call.getArgument(0));
    assertThat(controller.all()).containsExactly(existing);
    assertThat(controller.get(1L)).isSameAs(existing);
    Category created = new Category();
    created.setName("Clothes");
    assertThat(controller.create(created).getName()).isEqualTo("Clothes");
    Category updated = new Category();
    updated.setName("Updated");
    assertThat(controller.update(1L, updated).getId()).isEqualTo(1L);
    controller.delete(1L);
    verify(repo).delete(existing);
  }
}
