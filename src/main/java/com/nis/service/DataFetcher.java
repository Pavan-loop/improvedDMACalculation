package com.nis.service;

import com.nis.database.DatabaseConnection;
import com.nis.model.Stock;
import com.nis.model.StockDma;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DataFetcher {
    private static final Logger log = LogManager.getLogger(DataFetcher.class);

    public List<Stock> getData(Integer fromDay, Integer noOfDays) throws SQLException {
        log.info("Getting historical data from database...");
        List<Stock> stocks = new ArrayList<>();
        List<Integer> tradeDates = LastNTradeDate.getLastNDate(fromDay, noOfDays);
        if (tradeDates.isEmpty()) return stocks;
        String sql = "SELECT dt, code_id, market, closeprice FROM historicalpricelist WHERE dt = ANY (?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            Object[] dataArray = tradeDates.toArray();
            Array sqlArray = conn.createArrayOf("INTEGER", dataArray);
            stmt.setArray(1, sqlArray);
            stmt.setQueryTimeout(20);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Stock val = new Stock(
                        rs.getInt("dt"),
                        rs.getString("code_id"),
                        rs.getString("market"),
                        rs.getDouble("closeprice")
                );
                stocks.add(val);
            }
        } catch (Exception e) {
            log.error("Error fetching historical data", e);
        }
        log.info("Got historical stock data");
        return stocks;
    }

    public void insert(List<StockDma> avgResult) throws SQLException {
        log.info("Started inserting...");
        String insertQuery = """
                INSERT INTO priceriskfactor(dt, code, market, dma_200, dma_50, dma_13, dma_8, dma_5, updatesource, updatetime)
                VALUES (?,?,?,?,?,?,?,?,?,?);
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertQuery)) {

            for (StockDma stock : avgResult) {
                stmt.setInt(1, stock.getDt());
                stmt.setString(2, stock.getCode());
                stmt.setString(3, stock.getMarket());
                stmt.setDouble(4, stock.getDma200());
                stmt.setDouble(5, stock.getDma50());
                stmt.setDouble(6, stock.getDma13());
                stmt.setDouble(7, stock.getDma8());
                stmt.setDouble(8, stock.getDma5());
                stmt.setString(9, "riskcalscript");
                stmt.setString(10, getDateTime());
                stmt.addBatch();
            }
            stmt.executeBatch();
            log.info("Data Inserted to db");
        } catch (Exception e) {
            log.error("Error inserting data", e);
        }
    }

    public List<Stock> getHistory() {
        String sql = "SELECT dt, code_id, market, closeprice from historicalpricelist where dt='20250728'";
        List<Stock> stocks = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Stock stock = Stock.builder()
                        .dt(rs.getInt("dt"))
                        .code(rs.getString("code_id"))
                        .market(rs.getString("market"))
                        .closePrice(rs.getDouble("closeprice"))
                        .build();
                stocks.add(stock);
            }
        } catch (Exception e) {
            log.error("Error fetching history", e);
        }
        return stocks;
    }

    private String getDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd HH:mm:ss");
        return dateFormat.format(new Date());
    }
}
