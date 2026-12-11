package ru.university.retail.service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
@Slf4j
public class StockAlertService {
  private final List<SseEmitter> clients = new CopyOnWriteArrayList<>();

  public SseEmitter subscribe() {
    SseEmitter e = new SseEmitter(0L);
    clients.add(e);
    e.onCompletion(() -> clients.remove(e));
    e.onTimeout(() -> clients.remove(e));
    e.onError(x -> clients.remove(e));
    return e;
  }

  public void low(Long product, String title, Long store, int quantity, int limit) {
    var event =
        Map.<String, Object>of(
            "type",
            "LOW_STOCK",
            "productId",
            product,
            "productTitle",
            title,
            "storeId",
            store,
            "quantity",
            quantity,
            "threshold",
            limit);
    log.warn("Low stock alert: {}", event);
    for (var e : clients)
      try {
        e.send(SseEmitter.event().name("low-stock").data(event));
      } catch (IOException ex) {
        clients.remove(e);
      }
  }
}
