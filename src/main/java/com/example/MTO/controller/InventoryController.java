package com.example.MTO.controller;

import com.example.MTO.dto.*;
import com.example.MTO.service.HistoryLogsService;
import com.example.MTO.service.InventoryService;
import com.example.MTO.service.RoomService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/mto/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final RoomService roomService;
    private final HistoryLogsService historyLogsService;

    public InventoryController(InventoryService inventoryService, RoomService roomService, HistoryLogsService historyLogsService) {
        this.inventoryService = inventoryService;
        this.roomService = roomService;
        this.historyLogsService = historyLogsService;
    }

    @GetMapping

    public String getAllInventory(Principal principal,Model model) {
        inventoryService.setFilter(principal.getName());
        System.out.println("=======!!!! " + principal.getName());
        
        JsonInventoryDto inventoryData = inventoryService.getAllInventory();

        List<InventoryDto> items = inventoryData.getList();
        List<RoomDto> rooms = roomService.getAllRooms().getList();

        long totalItems = items != null ? items.size() : 0;
        long activeItems = items != null ? items.stream()
                .filter(item -> "В эксплуатации".equals(item.getEquipmentStatus()))
                .count() : 0;
        long roomsCount = items != null ? items.stream()
                .map(InventoryDto::getDisplayRoom)
                .distinct()
                .count() : 0;

        model.addAttribute("inventoryList", items);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("activeItems", activeItems);
        model.addAttribute("roomsCount", roomsCount);
        model.addAttribute("currentDate",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        model.addAttribute("availableRooms", rooms);
        model.addAttribute("availableStatus", inventoryService.getAllStatuses());

        return "inventory";
    }

    @PostMapping("/{inventoryId}/room")
    public String updateInventoryRoom(
            @PathVariable Long inventoryId,
            @RequestParam String newRoomNumber,
            RedirectAttributes redirectAttributes) {

        try {
            if (newRoomNumber.toLowerCase().equals("null") || newRoomNumber == null || newRoomNumber.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Номер помещения не может быть пустым");
                return "redirect:/mto/inventory";
            }

            boolean updateSuccess = inventoryService.updateRoom(
                    inventoryId,
                    newRoomNumber.trim()
            );
            historyLogsService.createHistoryLogs(
                    inventoryId,
                    newRoomNumber.trim(),
                    inventoryService.getEquipmentStatusById(inventoryId)
            );

            if (updateSuccess) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Помещение успешно обновлено на: " + newRoomNumber);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Ошибка при обновлении помещения. Проверьте соединение с сервером.");
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка сервера: " + e.getMessage());
        }

        return "redirect:/mto/inventory";
    }

    @PostMapping("/{inventoryId}/status")
    public String updateInventoryStatus(
            @PathVariable Long inventoryId,
            @RequestParam String newEquipmentStatus,
            RedirectAttributes redirectAttributes) {

        try {
            if (newEquipmentStatus.toLowerCase().equals("null") || newEquipmentStatus == null || newEquipmentStatus.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Статус оборудования не может быть пустым");
                return "redirect:/mto/inventory";
            }

            boolean updateSuccess = inventoryService.updateStatus(
                    inventoryId,
                    newEquipmentStatus.trim()
            );
            historyLogsService.createHistoryLogs(
                    inventoryId,
                    inventoryService.getRoomNumberById(inventoryId),
                    newEquipmentStatus.trim()
            );

            if (updateSuccess) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Помещение успешно обновлено на: " + newEquipmentStatus);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Ошибка при обновлении помещения. Проверьте соединение с сервером.");
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка сервера: " + e.getMessage());
        }

        return "redirect:/mto/inventory";
    }

    @GetMapping("/rooms")
    @ResponseBody
    public JsonRoomDto getAllRoomsJson() {
        return roomService.getAllRooms();
    }

    @GetMapping("/details/{inventoryId}")
    public String getInventoryDetails(@PathVariable("inventoryId") String inventoryId, Model model) {
        try {
            InventoryDto inventory = inventoryService.getInventoryDetails(inventoryId);
            JsonHistoryLogsDto historyLogs = historyLogsService.getHistoryLogsByInventoryId(inventoryId);
            List<HistoryLogsDto> logs = historyLogs.getList();

            if (inventory != null) {
                model.addAttribute("inventory", inventory);
                model.addAttribute("logs", logs);
                model.addAttribute("currentDate",
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));

                return "inventory-details";
            } else {
                return "redirect:/mto/inventory";
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при получении данных: " + e.getMessage());
            return "redirect:/mto/inventory";
        }
    }
}