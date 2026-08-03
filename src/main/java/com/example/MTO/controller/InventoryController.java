package com.example.MTO.controller;

import com.example.MTO.dto.HistoryLogsDto;
import com.example.MTO.dto.InventoryDto;
import com.example.MTO.dto.JsonHistoryLogsDto;
import com.example.MTO.dto.JsonInventoryDto;
import com.example.MTO.models.AppUserDetails;
import com.example.MTO.service.HistoryLogsService;
import com.example.MTO.service.InventoryService;
import com.example.MTO.service.RoomService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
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

    private String getCurrentMol() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AppUserDetails) {
            return ((AppUserDetails) authentication.getPrincipal()).getDisplay_name();
        }
        throw new IllegalStateException("User not authenticated or principal is not AppUserDetails");
    }

    @GetMapping
    public String getAllInventory(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String inventoryStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate writeOffDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate writeOffDateTo,
            Model model) {

        String display_name = getCurrentMol();
        System.out.println("Display Name: " + display_name);

        if (inventoryStatus != null && inventoryStatus.trim().isEmpty()) {
            inventoryStatus = null;
        }

        JsonInventoryDto inventoryData;
        inventoryData = inventoryService.getAllInventoryWithParameters(search, inventoryStatus, startDateFrom, startDateTo, writeOffDateFrom, writeOffDateTo);
        model.addAttribute("search", search);
        model.addAttribute("inventoryStatus", inventoryStatus);
        model.addAttribute("startDateFrom", startDateFrom);
        model.addAttribute("startDateTo", startDateTo);
        model.addAttribute("writeOffDateFrom", writeOffDateFrom);
        model.addAttribute("writeOffDateTo", writeOffDateTo);

        List<InventoryDto> items = inventoryData.getList();
        JsonInventoryDto roomsInventoryData = inventoryService.getAllInventory();
        List<String> molRooms = roomService.getMolRooms(roomsInventoryData, getCurrentMol());
        List<String> othersRooms = roomService.getOthersRooms(roomsInventoryData, getCurrentMol());
        boolean isAbleToChange = inventoryService.isAbleToChange(display_name, items);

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
        model.addAttribute("molRooms", molRooms);
        model.addAttribute("othersRooms", othersRooms);
        model.addAttribute("availableStatus", inventoryService.getAllStatuses());
        model.addAttribute("isAbleToChange", isAbleToChange);
        model.addAttribute("baseUrl", inventoryService.getBASE_URL());

        return "inventory";
    }

    @GetMapping("/room/{roomNumber}")
    public String getRoomInventory(
            @PathVariable String roomNumber,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String inventoryStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDateTo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate writeOffDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate writeOffDateTo,
            Model model) {

        inventoryService.setRoomNumberFilter(roomNumber);
        JsonInventoryDto inventoryData;

        inventoryData = inventoryService.getRoomInventoryWithParameters(search, inventoryStatus, startDateFrom, startDateTo, writeOffDateFrom, writeOffDateTo);
        model.addAttribute("search", search);
        model.addAttribute("inventoryStatus", inventoryStatus);
        model.addAttribute("startDateFrom", startDateFrom);
        model.addAttribute("startDateTo", startDateTo);
        model.addAttribute("writeOffDateFrom", writeOffDateFrom);
        model.addAttribute("writeOffDateTo", writeOffDateTo);

        List<InventoryDto> items = inventoryData.getList();
        JsonInventoryDto roomsInventoryData = inventoryService.getAllInventory();
        List<String> molRooms = roomService.getMolRooms(roomsInventoryData, getCurrentMol());
        List<String> othersRooms = roomService.getOthersRooms(roomsInventoryData, getCurrentMol());

        String display_name = getCurrentMol();
        boolean isAbleToChange = inventoryService.isAbleToChange(display_name, items);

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
        model.addAttribute("molRooms", molRooms);
        model.addAttribute("othersRooms", othersRooms);
        model.addAttribute("availableStatus", inventoryService.getAllStatuses());
        model.addAttribute("isAbleToChange", isAbleToChange);
        model.addAttribute("currentRoom", roomNumber);
        model.addAttribute("baseUrl", inventoryService.getBASE_URL());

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
                    inventoryService.getInventoryStatusById(inventoryId),
                    inventoryService.getInventoryNotesById(inventoryId)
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
                    newInventoryStatus.trim(),
                    inventoryService.getInventoryNotesById(inventoryId)
            );

            if (updateSuccess) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Статус успешно обновлён на: " + newInventoryStatus);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Ошибка при обновлении статуса. Проверьте соединение с сервером.");
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка сервера: " + e.getMessage());
        }

        return "redirect:/mto/inventory";
    }
    
    @GetMapping("/details/{inventoryId}")
    public String getInventoryDetails(
            @PathVariable("inventoryId") String inventoryId,
            Model model) {

        try {
            InventoryDto inventory = inventoryService.getInventoryDetails(inventoryId);
            historyLogsService.setHistoryLogsFilter(inventoryId);
            JsonHistoryLogsDto historyLogs = historyLogsService.getHistoryLogsByInventoryId();
            List<HistoryLogsDto> logs = historyLogs.getList();
            JsonInventoryDto roomsInventoryData = inventoryService.getAllInventory();
            List<String> molRooms = roomService.getMolRooms(roomsInventoryData, getCurrentMol());
            boolean isAbleToChange = inventoryService.isDetailsAbleToChange(getCurrentMol(), inventory);

            if (inventory != null) {
                model.addAttribute("inventory", inventory);
                model.addAttribute("historyLogs", logs);
                model.addAttribute("currentDate",
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
                model.addAttribute("molRooms", molRooms);
                model.addAttribute("availableStatus", inventoryService.getAllStatuses());
                model.addAttribute("isAbleToChange", isAbleToChange);
                model.addAttribute("baseUrl", inventoryService.getBASE_URL());

                return "inventory-details";
            } else {
                return "redirect:/mto/inventory";
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Ошибка при получении данных: " + e.getMessage());
            return "redirect:/mto/inventory";
        }
    }

    @PostMapping("/details/{inventoryId}/update")
    public String updateInventoryDetails(
            @PathVariable Long inventoryId,
            @RequestParam String newRoomNumber,
            @RequestParam String newInventoryStatus,
            @RequestParam String newNotes,
            RedirectAttributes redirectAttributes) {

        try {
            if (newRoomNumber.toLowerCase().equals("null") || newRoomNumber == null || newRoomNumber.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Номер аудитории не может быть пустым!");
                return "redirect:/mto/inventory/details/" + inventoryId;
            }
            if (newInventoryStatus.toLowerCase().equals("null") || newInventoryStatus == null || newInventoryStatus.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Статус оборудования не может быть пустым!");
                return "redirect:/mto/inventory/details/" + inventoryId;
            }
            if (newNotes.toLowerCase().equals("null") || newNotes == null) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Примечания оборудования не могут быть пустыми!");
                return "redirect:/mto/inventory/details/" + inventoryId;
            }

            boolean updateRoomSuccess = inventoryService.updateRoom(
                    inventoryId,
                    newRoomNumber.trim()
            );
            boolean updateStatusSuccess = inventoryService.updateStatus(
                    inventoryId,
                    newInventoryStatus.trim()
            );
            boolean updateNotesSuccess = inventoryService.updateNotes(
                    inventoryId,
                    newNotes.trim()
            );
            historyLogsService.createHistoryLogs(
                    inventoryId,
                    newRoomNumber.trim(),
                    newInventoryStatus.trim(),
                    newNotes.trim()
            );

            if (updateRoomSuccess && updateStatusSuccess && updateNotesSuccess) {
                redirectAttributes.addFlashAttribute("successMessage",
                        "Данные оборудования успешно обновлены!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Ошибка при обновлении данных. Проверьте соединение с сервером.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Ошибка сервера: " + e.getMessage());
        }

        return "redirect:/mto/inventory/details/" + inventoryId;
    }

    @PostMapping("/details/{inventoryId}/images")
    public String addMultipleImages(
            @PathVariable Long inventoryId,
            @RequestParam("files") List<MultipartFile> files,
            RedirectAttributes redirectAttributes) {

        int successCount = inventoryService.addImages(inventoryId, files);

        if (successCount > 0) {
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("Успешно добавлено %d фото", successCount));
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Не удалось добавить ни одного фото. Проверьте файлы.");
        }

        return "redirect:/mto/inventory/details/" + inventoryId;
    }

    @PostMapping("/details/{inventoryId}/images/{imageId}")
    public String deleteImages(
            @PathVariable Long inventoryId,
            @PathVariable String imageId,
            RedirectAttributes redirectAttributes) {

        boolean success = inventoryService.deleteImages(inventoryId, imageId);

        if (success) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Фото успешно удалено");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Не удалось удалить фото.");
        }

        return "redirect:/mto/inventory/details/" + inventoryId;
    }
}