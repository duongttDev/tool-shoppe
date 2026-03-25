package org.shoppe.toolshoppe.controller;

import org.shoppe.toolshoppe.model.ProductReport;
import org.shoppe.toolshoppe.model.ReportResponse;
import org.shoppe.toolshoppe.service.ExcelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ReportController {

    @Autowired
    private ExcelService excelService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/upload")
    public String upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam Map<String, String> params,
            Model model) {

        try {
            Map<String, Integer> thuyMap = new HashMap<>();

            for (String key : params.keySet()) {
                if (key.startsWith("thuy_")) {
                    String product = key.replace("thuy_", "");
                    int value = Integer.parseInt(params.get(key));
                    thuyMap.put(product, value);
                }
            }

            ReportResponse response = excelService.process(file, thuyMap);

            double totalRevenue = 0;
            double totalProfit = 0;
            double totalThuyProfit = 0;

            for (ProductReport r : response.getReports()) {
                totalRevenue += r.getRevenue();
                totalProfit += r.getProfit();
                totalThuyProfit += r.getThuyProfit();
            }

            model.addAttribute("reports", response.getReports());
            model.addAttribute("fromDate", response.getFromDate());
            model.addAttribute("toDate", response.getToDate());
            model.addAttribute("totalRevenue", totalRevenue);
            model.addAttribute("totalProfit", totalProfit);
            model.addAttribute("totalThuyProfit", totalThuyProfit);

        } catch (Exception e) {
            model.addAttribute("error", "Lỗi!");
        }

        return "result";
    }
}