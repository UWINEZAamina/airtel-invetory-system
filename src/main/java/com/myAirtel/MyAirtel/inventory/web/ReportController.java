package com.myAirtel.MyAirtel.inventory.web;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.myAirtel.MyAirtel.inventory.model.AssetMovement;
import com.myAirtel.MyAirtel.inventory.model.AssetStatus;
import com.myAirtel.MyAirtel.inventory.model.DeviceType;
import com.myAirtel.MyAirtel.inventory.service.InventoryService;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final InventoryService inventoryService;

    public ReportController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @ModelAttribute("deviceTypes")
    public DeviceType[] deviceTypes() {
        return DeviceType.values();
    }

    @ModelAttribute("assetStatuses")
    public AssetStatus[] assetStatuses() {
        return AssetStatus.values();
    }

    @GetMapping
    public String report(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                         @RequestParam(required = false) String department,
                         @RequestParam(required = false) DeviceType deviceType,
                         @RequestParam(required = false) AssetStatus status,
                         Model model) {
        model.addAttribute("movements", inventoryService.findMovements(fromDate, toDate, department, deviceType, status));
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("department", department);
        model.addAttribute("selectedDeviceType", deviceType);
        model.addAttribute("selectedStatus", status);
        return "reports/index";
    }

    @GetMapping(value = "/export/csv")
    public ResponseEntity<String> exportCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) DeviceType deviceType,
            @RequestParam(required = false) AssetStatus status) {
        List<AssetMovement> movements = inventoryService.findMovements(fromDate, toDate, department, deviceType, status);

        StringBuilder csv = new StringBuilder();
        csv.append("Date,AssetTag,DeviceType,Movement,FromOwner,ToOwner,Department,Status,Notes\n");
        for (AssetMovement movement : movements) {
            csv.append(csvValue(movement.getMovementDate()))
                    .append(',').append(csvValue(movement.getAsset().getAssetTag()))
                    .append(',').append(csvValue(movement.getAsset().getDeviceType()))
                    .append(',').append(csvValue(movement.getMovementType()))
                    .append(',').append(csvValue(movement.getFromOwner()))
                    .append(',').append(csvValue(movement.getToOwner()))
                    .append(',').append(csvValue(movement.getToDepartment()))
                    .append(',').append(csvValue(movement.getAsset().getStatus()))
                    .append(',').append(csvValue(movement.getNotes()))
                    .append('\n');
        }

        String filename = "asset-report-" + LocalDate.now() + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=" + StandardCharsets.UTF_8.name()))
                .body(csv.toString());
    }

    private String csvValue(Object value) {
        if (value == null) {
            return "\"\"";
        }
        String text = String.valueOf(value).replace("\"", "\"\"");
        return "\"" + text + "\"";
    }
}
