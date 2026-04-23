package com.packt.modern.api.delegate;

import com.packt.modern.api.hateoas.PaymentRepresentationModelAssembler;
import com.packt.modern.openapi.api.PaymentApiDelegate;
import com.packt.modern.openapi.api.model.Authorization;
import com.packt.modern.openapi.api.model.PaymentReq;
import com.packt.modern.api.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
/**
 * @author : github.com/sharmasourabh
 * @project : Chapter06 - Modern API Development with Spring and Spring Boot
 **/
@Component
@RequiredArgsConstructor
public class PaymentDelegate implements PaymentApiDelegate {

  private final PaymentService service;
  private final PaymentRepresentationModelAssembler assembler;

  @Override
  public ResponseEntity<Authorization> authorize(@Valid PaymentReq paymentReq) {
    return null;
  }

  @Override
  public ResponseEntity<Authorization> getOrdersPaymentAuthorization(
      @NotNull @Valid String id) {
    return null;
  }
}
