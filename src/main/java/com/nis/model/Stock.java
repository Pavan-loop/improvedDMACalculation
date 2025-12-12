package com.nis.model;

import lombok.*;

@AllArgsConstructor
@ToString
@Getter
@Setter
@Builder
public class Stock {
    private Integer dt;
    private String code;
    private String market;
    private double closePrice;
}
