package ru.university.retail;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(
    tags = {
      @Tag(name = "Авторизация"),
      @Tag(name = "Пользователи"),
      @Tag(name = "Роли"),
      @Tag(name = "Разрешения"),
      @Tag(name = "Категории"),
      @Tag(name = "Поставщики"),
      @Tag(name = "Магазины"),
      @Tag(name = "Товары"),
      @Tag(name = "Склад"),
      @Tag(name = "Продажи"),
      @Tag(name = "Аналитика"),
      @Tag(name = "Отчёты по выручке"),
      @Tag(name = "Импорт прайс-листа")
    })
@SpringBootApplication
public class RetailApplication {
  public static void main(String[] args) {
    SpringApplication.run(RetailApplication.class, args);
  }
}
