package com.nis.service;

import com.nis.database.DatabaseConnection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class HolidayFetcher {
    private static final Logger log = LogManager.getLogger(HolidayFetcher.class);

    public static Set<Integer> fetchHolidays() {
        log.info("Getting holidays data");
        Set<Integer> holiday = new HashSet<>();
        String sql = "SELECT dt from nseholiday";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setQueryTimeout(20);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                holiday.add(rs.getInt("dt"));
            }
        } catch (Exception e) {
            log.error("Error fetching holidays data", e);
        }
        log.info("Got holidays data");
        return holiday;
    }
}