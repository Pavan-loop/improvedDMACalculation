package com.nis.main;

import com.nis.model.StockDma;
import org.apache.logging.log4j.LogManager;
import picocli.CommandLine;
import com.nis.service.CalculateDma;
import com.nis.service.DataFetcher;
import org.apache.logging.log4j.Logger;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

public class StocksDmaCalculation implements Runnable {
    @CommandLine.Option(names = "--fromdate")
    Integer fromDate;

    @CommandLine.Option(names = "--last")
    int lst;

    private static final Logger log = LogManager.getLogger(StocksDmaCalculation.class);

    public static void main(String[] args) {
        new CommandLine(new StocksDmaCalculation()).execute(args);
    }

    @Override
    public void run() {
        if (fromDate == null) {
            fromDate = Integer.parseInt(getDateTime());
        }

        log.info("Program started...");

        CalculateDma calculateDma = new CalculateDma();
        DataFetcher dataFetcher = new DataFetcher();

        try {
            log.info("calculating {} day/s data", lst == 0 ? lst+1 : lst);
            log.info("From date: {}", fromDate);
            List<StockDma> result = calculateDma.calculate(fromDate, lst);
            dataFetcher.insert(result);
            log.info("Bye, have a nice day!");


        } catch (Exception e) {
            log.error("Error during calculation", e);
        }
    }

    private String getDateTime() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        return dateFormat.format(cal.getTime()).toLowerCase();
    }
}