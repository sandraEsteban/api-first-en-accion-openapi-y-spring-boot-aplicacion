package com.packt.modern.api.service;

import com.packt.modern.api.entity.CardEntity;
import com.packt.modern.openapi.api.model.AddCardReq;
import java.util.Optional;
import jakarta.validation.Valid;

/**
 * @author : github.com/sharmasourabh
 * @project : Chapter06 - Modern API Development with Spring and Spring Boot
 **/
public interface CardService {
  void deleteCardById(String id);
  Iterable<CardEntity> getAllCards();
  Optional<CardEntity> getCardById(String id);
  Optional<CardEntity> registerCard(@Valid AddCardReq addCardReq);
}
