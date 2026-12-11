package ru.university.retail.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

class StockAlertServiceTest {
  @Test
  void subscribeRegistersEmitterAndLowStockBroadcastsEvent() throws Exception {
    StockAlertService service = new StockAlertService();
    SseEmitter subscribed = service.subscribe();
    assertThat(subscribed).isNotNull();
    assertThat(clients(service)).contains(subscribed);

    SseEmitter emitter = mock(SseEmitter.class);
    clients(service).add(emitter);
    service.low(7L, "T-shirt", 1L, 3, 5);
    verify(emitter).send(any(SseEmitter.SseEventBuilder.class));
  }

  @Test
  void removesClientWhenSendingFails() throws Exception {
    StockAlertService service = new StockAlertService();
    SseEmitter emitter = mock(SseEmitter.class);
    clients(service).add(emitter);
    doThrow(new IOException("disconnected"))
        .when(emitter)
        .send(any(SseEmitter.SseEventBuilder.class));

    service.low(7L, "T-shirt", 1L, 3, 5);

    assertThat(clients(service)).doesNotContain(emitter);
  }

  @SuppressWarnings("unchecked")
  private static List<SseEmitter> clients(StockAlertService service) throws Exception {
    Field field = StockAlertService.class.getDeclaredField("clients");
    field.setAccessible(true);
    return (List<SseEmitter>) field.get(service);
  }
}
