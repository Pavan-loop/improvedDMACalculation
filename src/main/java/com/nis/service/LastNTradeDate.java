package com.nis.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class LastNTradeDate {
    private static final Logger log = LogManager.getLogger(LastNTradeDate.class);

    public static List<Integer> getLastNDate(Integer fromDate, int n) throws SQLException {
        log.info("Getting valid trading dates");

        String dateStr = String.valueOf(fromDate);
        DateTimeFormatter anotherFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate localDate = LocalDate.parse(dateStr, anotherFormatter);

        List<Integer> result = new ArrayList<>();

        Set<Integer> holidays = HolidayFetcher.fetchHolidays();

        DateTimeFormatter formatter = DateTimeFormatter.BASIC_ISO_DATE;
        while (result.size() < n) {
            int yyyymmdd = Integer.parseInt(localDate.format(formatter));
            boolean isWeekend = localDate.getDayOfWeek() == DayOfWeek.SATURDAY || localDate.getDayOfWeek() == DayOfWeek.SUNDAY;
            boolean isHoliday = holidays.contains(yyyymmdd);

            if (!isWeekend && !isHoliday) {
                result.add(yyyymmdd);
            }
            localDate = localDate.minusDays(1);
        }
        log.info("Got valid trading date");
        return result;
    }
}
