package com.packt.modern.api.delegate;

import static org.springframework.http.ResponseEntity.notFound;
import static org.springframework.http.ResponseEntity.ok;

import com.packt.modern.api.hateoas.OrderRepresentationModelAssembler;
import com.packt.modern.openapi.api.OrderApiDelegate;
import com.packt.modern.openapi.api.model.NewOrder;
import com.packt.modern.openapi.api.model.Order;
import com.packt.modern.api.service.OrderService;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * @author : github.com/sharmasourabh
 * @project : Chapter06 - Modern API Development with Spring and Spring Boot
 **/
@Component
@RequiredArgsConstructor
public class OrderDelegate implements OrderApiDelegate {

  private final OrderRepresentationModelAssembler assembler;
  private final OrderService service;

//  @Override
//  public ResponseEntity<Order> addOrder(NewOrder newOrder) {
//    return service.addOrder(newOrder).map(assembler::toModel).map(ResponseEntity::ok)
//        .orElse(notFound().build());
//  }

  @Override
  public ResponseEntity<List<Order>> getOrdersByCustomerId(@NotNull @Valid String customerId) {
    return ok(assembler.toListModel(service.getOrdersByCustomerId(customerId)));
  }

  @Override
  public ResponseEntity<Order> getByOrderId(String id) {
    return service.getByOrderId(id).map(assembler::toModel).map(ResponseEntity::ok)
        .orElse(notFound().build());
  }
}
