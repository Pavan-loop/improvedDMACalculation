package com.nis.model;

import lombok.*;

@AllArgsConstructor
@ToString
@Getter
@Setter
@NoArgsConstructor
public class StockDma {
    private Integer dt;
    private String code;
    private String market;
    private double dma200, dma50, dma13, dma8, dma5;
}
