package com.nis.service;

import com.nis.model.Stock;
import com.nis.model.StockDma;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

public class CalculateDma {
    private static final int WINDOW_SIZE_200 = 200;
    private static final int WINDOW_SIZE_50 = 50;
    private static final int WINDOW_SIZE_13 = 13;
    private static final int WINDOW_SIZE_8 = 8;
    private static final int WINDOW_SIZE_5 = 5;

    DataFetcher dataFetcher = new DataFetcher();
    private static final Logger log = LogManager.getLogger(CalculateDma.class);
    public List<StockDma> calculate(Integer fromDate, int noOfDays) {
        List<StockDma> result = new ArrayList<>();
        try {
            log.info("calculation started");
            List<Stock> receivedData = dataFetcher.getData(fromDate, WINDOW_SIZE_200 + noOfDays);

            log.info("Getting valid date for validation");
            List<Integer> validDates = LastNTradeDate.getLastNDate(fromDate, WINDOW_SIZE_200 + noOfDays);

            log.info("Calculating...");
            for (int i=0;i<=noOfDays; i++) {
                Map<String, Double> dma200 = calculateDma(receivedData, validDates.subList(i , WINDOW_SIZE_200 + i));
                Map<String, Double> dma50 = calculateDma(receivedData, validDates.subList(i, WINDOW_SIZE_50 + i));
                Map<String, Double> dma13 = calculateDma(receivedData, validDates.subList(i, WINDOW_SIZE_13 + i));
                Map<String, Double> dma8 = calculateDma(receivedData, validDates.subList(i, WINDOW_SIZE_8 + i));
                Map<String, Double> dma5 = calculateDma(receivedData, validDates.subList(i, WINDOW_SIZE_5 + i));
                Set<String> allCodes = new HashSet<>();
                allCodes.addAll(dma200.keySet());
                allCodes.addAll(dma50.keySet());
                allCodes.addAll(dma13.keySet());
                allCodes.addAll(dma8.keySet());
                allCodes.addAll(dma5.keySet());


                for (String code : allCodes) {
                    String[] part = code.split("::");
                    StockDma stockDma = new StockDma();
                    stockDma.setDt(validDates.get(i));
                    stockDma.setCode(part[0]);
                    stockDma.setMarket(part[1]);
                    stockDma.setDma200(BigDecimal.valueOf(dma200.getOrDefault(code, 0.0))
                    .setScale(2, RoundingMode.HALF_UP).doubleValue());
                    stockDma.setDma50(BigDecimal.valueOf(dma50.getOrDefault(code, 0.0))
                    .setScale(2, RoundingMode.HALF_UP).doubleValue());
                    stockDma.setDma13(BigDecimal.valueOf(dma13.getOrDefault(code, 0.0))
                    .setScale(2, RoundingMode.HALF_UP).doubleValue());
                    stockDma.setDma8(BigDecimal.valueOf(dma8.getOrDefault(code, 0.0))
                    .setScale(2, RoundingMode.HALF_UP).doubleValue());
                    stockDma.setDma5(BigDecimal.valueOf(dma5.getOrDefault(code, 0.0))
                    .setScale(2, RoundingMode.HALF_UP).doubleValue());
                    result.add(stockDma);
                }
            }
            log.info("Calculation done");
            return result;
        } catch (Exception e) {
            log.error("Error while calculating DMA", e);
        }
        return result;
    }

    private Map<String, Double> calculateDma(List<Stock> data, List<Integer> dates) {
        Set<Integer> dateSet = new HashSet<>(dates);
        return data.stream()
                .filter(s -> dateSet.contains(s.getDt()))
                .collect(Collectors.groupingBy(
                        stock -> stock.getCode() + "::" + stock.getMarket(),
                                Collectors.averagingDouble(Stock::getClosePrice)
                ));
    }
}

