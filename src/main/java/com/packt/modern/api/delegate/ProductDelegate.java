package com.packt.modern.api.delegate;

import static org.springframework.http.ResponseEntity.ok;

import com.packt.modern.api.hateoas.ProductRepresentationModelAssembler;
import com.packt.modern.api.service.ProductService;
import com.packt.modern.openapi.api.ProductApiDelegate;
import com.packt.modern.openapi.api.model.Product;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * @author : github.com/sharmasourabh
 * @project : Chapter06 - Modern API Development with Spring and Spring Boot
 **/
@Component
@RequiredArgsConstructor
public class ProductDelegate implements ProductApiDelegate {

  private final ProductService service;
  private final ProductRepresentationModelAssembler assembler;

  @Override
  public ResponseEntity<Product> getProduct(String id) {
    return service.getProduct(id).map(assembler::toModel).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @Override
  public ResponseEntity<List<Product>> queryProducts(@Valid String tag, @Valid String name,
      @Valid Integer page, @Valid Integer size) {
    return ok(assembler.toListModel(service.getAllProducts()));
  }
}
