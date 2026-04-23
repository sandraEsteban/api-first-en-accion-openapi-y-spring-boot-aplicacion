package com.packt.modern.api.delegate;

import com.packt.modern.api.hateoas.ShipmentRepresentationModelAssembler;
import com.packt.modern.api.service.ShipmentService;
import com.packt.modern.openapi.api.ShipmentApiDelegate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author : github.com/sharmasourabh
 * @project : Chapter06 - Modern API Development with Spring and Spring Boot
 **/
@Component
@RequiredArgsConstructor
public class ShipmentDelegate implements ShipmentApiDelegate {

  private ShipmentService service;
  private final ShipmentRepresentationModelAssembler assembler;

//  @Override
//  public ResponseEntity<List<Shipment>> getShipmentByOrderId(String id) {
//    return ResponseEntity.ok(assembler.toListModel(service.getShipmentByOrderId(id)));
//  }
}
