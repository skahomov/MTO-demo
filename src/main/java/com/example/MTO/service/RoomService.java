package com.example.MTO.service;

import com.example.MTO.dto.JsonRoomDto;
import com.example.MTO.dto.RoomDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class RoomService {
    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.api-rooms}")
    private String ROOMS_API_URL;

    private final RestTemplate restTemplate;

    public RoomService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public JsonRoomDto getAllRooms() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonRoomDto> response = restTemplate.exchange(
                    ROOMS_API_URL,
                    HttpMethod.GET,
                    entity,
                    JsonRoomDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }

        } catch (Exception e) {
            System.out.println("Ошибка при получении помещений: " + e.getMessage());
        }

        return createEmptyRoomResponse();
    }

    public RoomDto getRoomById(Long roomId) {
        try {
            String url = ROOMS_API_URL + "/" + roomId;

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);

            ResponseEntity<RoomDto> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    RoomDto.class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }

        } catch (Exception e) {
            System.out.println("Ошибка при получении помещения: " + e.getMessage());
        }

        return null;
    }

    private JsonRoomDto createEmptyRoomResponse() {
        JsonRoomDto empty = new JsonRoomDto();
        return empty;
    }
}
