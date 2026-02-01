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
    public String getAllInventory(Principal principal, Model model) {
        inventoryService.setInventoryFilter(principal.getName());
        System.out.println("=======!!!! " + principal.getName());

        JsonInventoryDto inventoryData = inventoryService.getAllInventory();

        List<InventoryDto> items = inventoryData.getList();
        List<RoomDto> rooms = roomService.getAllRooms().getList();
        boolean isAbleToChange = inventoryService.isAbleToChange(principal.getName(), items);

        long totalItems = items != null ? items.size() : 0;
        long activeItems = items != null ? items.stream()
                .filter(item -> "В эксплуатации".equals(item.getInventoryStatus()))
                .count() : 0;
        long roomsCount = items != null ? items.stream()
                .map(InventoryDto::getDisplayRoomNum)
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
        model.addAttribute("isAbleToChange", isAbleToChange);

        return "inventory";
    }

    @GetMapping("/room/{roomNumber}")
    public String getRoomInventory(@PathVariable String roomNumber, Principal principal, Model model) {
        inventoryService.setRoomNumberFilter(roomNumber);
        JsonInventoryDto inventoryData = inventoryService.getRoomInventory();

        List<InventoryDto> items = inventoryData.getList();
        List<RoomDto> rooms = roomService.getAllRooms().getList();
        boolean isAbleToChange = inventoryService.isAbleToChange(principal.getName(), items);

        long totalItems = items != null ? items.size() : 0;
        long activeItems = items != null ? items.stream()
                .filter(item -> "В эксплуатации".equals(item.getInventoryStatus()))
                .count() : 0;
        long roomsCount = items != null ? items.stream()
                .map(InventoryDto::getDisplayRoomNum)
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
        model.addAttribute("isAbleToChange", isAbleToChange);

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
                        "Номер аудитории не может быть пустым");
                return "redirect:/mto/inventory";
            }

            boolean updateSuccess = inventoryService.updateRoom(
                    inventoryId,
                    newRoomNumber.trim()
            );
            historyLogsService.createHistoryLogs(
                    inventoryId,
                    newRoomNumber.trim(),
                    inventoryService.getInventoryStatusById(inventoryId)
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
            @RequestParam String newInventoryStatus,
            RedirectAttributes redirectAttributes) {

        try {
            if (newInventoryStatus.toLowerCase().equals("null") || newInventoryStatus == null || newInventoryStatus.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Статус оборудования не может быть пустым");
                return "redirect:/mto/inventory";
            }

            boolean updateSuccess = inventoryService.updateStatus(
                    inventoryId,
                    newInventoryStatus.trim()
            );
            historyLogsService.createHistoryLogs(
                    inventoryId,
                    inventoryService.getRoomNumberById(inventoryId),
                    newInventoryStatus.trim()
            );

            if (updateSuccess) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Помещение успешно обновлено на: " + newInventoryStatus);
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
    public String getInventoryDetails(@PathVariable("inventoryId") String inventoryId, Principal principal, Model model) {
        try {
            InventoryDto inventory = inventoryService.getInventoryDetails(inventoryId);
            historyLogsService.setHistoryLogsFilter(inventoryId);
            JsonHistoryLogsDto historyLogs = historyLogsService.getHistoryLogsByInventoryId();
            List<HistoryLogsDto> logs = historyLogs.getList();
            List<RoomDto> rooms = roomService.getAllRooms().getList();
            boolean isAbleToChange = inventoryService.isDetailsAbleToChange(principal.getName(), inventory);

            if (inventory != null) {
                model.addAttribute("inventory", inventory);
                model.addAttribute("historyLogs", logs);
                model.addAttribute("currentDate",
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
                model.addAttribute("availableRooms", rooms);
                model.addAttribute("availableStatus", inventoryService.getAllStatuses());
                model.addAttribute("isAbleToChange", isAbleToChange);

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