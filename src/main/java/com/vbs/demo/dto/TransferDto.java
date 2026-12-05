package com.vbs.demo.dto;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

  @Data
  @AllArgsConstructor
  @NoArgsConstructor
public class TransferDto {
    String username;
    int id;
    double amount;
}
