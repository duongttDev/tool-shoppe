package org.shoppe.toolshoppe.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.shoppe.toolshoppe.model.ProductReport;
import org.shoppe.toolshoppe.model.ReportResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.time.ZoneId;

import java.util.*;

@Service
public class ExcelService {

    public ReportResponse process(MultipartFile file, Map<String, Integer> thuyMap) throws Exception{

        Map<String, Double> revenueMap = new HashMap<>();
        Map<String, Integer> countMap = new HashMap<>();

        Map<String, Double> costMap = Map.of(
                "Thú Ú Nu", 22000.0,
                "Nấm Mini", 10000.0,
                "Thú ú mini", 14000.0,
                "Bóng Thể Thao", 11000.0,
                "Chim cánh cụt", 55000.0,
                "Bạch Tuộc Mini", 5000.0,
                "Thú Dễ Thương", 25000.0,
                "Cặp Đôi", 30000.0
        );

        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);

        LocalDate minDate = null;
        LocalDate maxDate = null;

        for (int i = 3; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Cell nameCell = row.getCell(1);
            Cell revenueCell = row.getCell(2);
            Cell dateCell = row.getCell(4);

            if (nameCell == null || revenueCell == null) continue;

            String name = nameCell.toString().trim();

            double revenue;
            try {
                if (revenueCell.getCellType() == CellType.NUMERIC) {
                    revenue = revenueCell.getNumericCellValue();
                } else {
                    revenue = Double.parseDouble(revenueCell.toString().replace(",", ""));
                }
            } catch (Exception e) {
                continue;
            }

            if (revenue <= 0) continue;

            // ===== mapping =====
            String key = null;
            if (name.contains("Thú Ú Nu")) key = "Thú Ú Nu";
            else if (name.contains("Nấm Mini")) key = "Nấm Mini";
            else if (name.contains("Bạch Tuộc")) key = "Bạch Tuộc Mini";
            else if (name.contains("Dây đeo điện thoại")) key = "Thú ú mini";
            else if (name.contains("Chim cánh cụt")) key = "Chim cánh cụt";
            else if (name.contains("Bóng Thể Thao")) key = "Bóng Thể Thao";
            else if (name.contains("Thú Dễ Thương")) key = "Thú Dễ Thương";
            else if (name.contains("Cặp Đôi")) key = "Cặp Đôi";

            if (key == null) continue;

            revenueMap.put(key, revenueMap.getOrDefault(key, 0.0) + revenue);
            countMap.put(key, countMap.getOrDefault(key, 0) + 1);

            // ===== xử lý ngày =====
             dateCell = row.getCell(4);

            if (dateCell != null) {
                LocalDate date = null;

                try {
                    if (dateCell.getCellType() == CellType.NUMERIC) {
                        // Excel date chuẩn
                        date = dateCell.getDateCellValue()
                                .toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate();

                    } else {
                        // String date (case của bạn)
                        String raw = dateCell.toString().trim();

                        if (!raw.isEmpty() && raw.matches("\\d{4}-\\d{2}-\\d{2}")) {
                            date = LocalDate.parse(raw);
                        }
                    }

                    if (date != null) {
                        if (minDate == null || date.isBefore(minDate)) {
                            minDate = date;
                        }
                        if (maxDate == null || date.isAfter(maxDate)) {
                            maxDate = date;
                        }
                    }

                } catch (Exception ignored) {}
            }
        }

        workbook.close();

        // ===== build result =====
        List<ProductReport> result = new ArrayList<>();

        for (String product : revenueMap.keySet()) {
            int totalQty = countMap.get(product);
            double revenue = revenueMap.get(product);
            double avg = revenue / totalQty;

            double normalCost = costMap.getOrDefault(product, 0.0);

            int thuyQty = thuyMap.getOrDefault(product, 0);
            if (thuyQty > totalQty) thuyQty = totalQty;

            int normalQty = totalQty - thuyQty;

            double thuyCost = getThuyCost(product);

            double normalProfit = normalQty * (avg - normalCost);
            double thuyProfit = thuyQty * (avg - thuyCost);

            double totalProfit = normalProfit + thuyProfit;

            result.add(new ProductReport(
                    product,
                    totalQty,
                    revenue,
                    avg,
                    totalProfit,
                    thuyQty,
                    thuyProfit
            ));
        }

        result.sort((a, b) -> Double.compare(b.getRevenue(), a.getRevenue()));

        return new ReportResponse(result, minDate, maxDate);
    }

    private double getThuyCost(String product) {
        Map<String, Double> thuyCostMap = Map.of(
                "Nấm Mini", 5000.0,
                "Thú Ú Nu", 12000.0,
                "Thú ú mini", 8000.0,
                "Bóng Thể Thao", 7000.0,
                "Chim cánh cụt", 30000.0,
                "Bạch Tuộc Mini", 3000.0,
                "Thú Dễ Thương", 15000.0,
                "Cặp Đôi", 20000.0
        );

        return thuyCostMap.getOrDefault(product, 0.0);
    }
}
