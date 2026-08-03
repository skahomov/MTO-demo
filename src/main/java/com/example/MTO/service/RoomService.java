package com.example.MTO.service;

import com.example.MTO.dto.InventoryDto;
import com.example.MTO.dto.JsonInventoryDto;
import com.example.MTO.dto.JsonRoomDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomService {
    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.api-rooms}")
    private String ROOMS_API_URL;

    private final RestTemplate restTemplate;
    private final InventoryService inventoryService;

    public RoomService(RestTemplate restTemplate, InventoryService inventoryService) {
        this.restTemplate = restTemplate;
        this.inventoryService = inventoryService;
    }

    public List<String> getMolRooms(JsonInventoryDto inventoryData, String displayName) {
        try {
            return inventoryData.getList().stream()
                    .filter(item -> displayName.equals(item.getMolNum()))
                    .map(InventoryDto::getDisplayRoomNum)
                    .distinct()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Ошибка при получении помещений: " + e.getMessage());
        }

        return createEmptyRoomResponse();
    }

    public List<String> getOthersRooms(JsonInventoryDto inventoryData, String displayName) {
        try {
            return inventoryData.getList().stream()
                    .filter(item -> !displayName.equals(item.getMolNum()))
                    .map(InventoryDto::getDisplayRoomNum)
                    .distinct()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.out.println("Ошибка при получении помещений: " + e.getMessage());
        }

        return createEmptyRoomResponse();
    }

    private List<String> createEmptyRoomResponse() {
        JsonRoomDto empty = new JsonRoomDto();
        return (List<String>) empty;
    }
}
