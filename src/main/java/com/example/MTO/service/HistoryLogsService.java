package com.example.MTO.service;

import com.example.MTO.dto.JsonHistoryLogsDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class HistoryLogsService {
    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.api-history-logs-p1}")
    private String HISTORY_LOGS_API_URL_P1;

    @Value("${nocodb.api-history-logs-p2}")
    private String HISTORY_LOGS_API_URL_P2;

    @Value("${nocodb.api-create-history-logs}")
    private String CREATE_HISTORY_LOGS_API_URL;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonHistoryLogsDto getHistoryLogsByInventoryId(String inventoryId) {
        try {
            String url = HISTORY_LOGS_API_URL_P1 + inventoryId + HISTORY_LOGS_API_URL_P2;
            System.out.println("Делаем запрос к: " + url);

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonHistoryLogsDto> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    JsonHistoryLogsDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                System.out.println("Получен ответ от API");
                JsonHistoryLogsDto result = response.getBody();
                System.out.println("Успешно получено записей: " +
                        (result.getList() != null ? result.getList().size() : 0));
                return result;
            } else {
                System.out.println("Ошибка от API: " + response.getStatusCode());
                return createEmptyResponse();
            }

        } catch (Exception e) {
            System.out.println("Ошибка при запросе к API: " + e.getMessage());
            return createEmptyResponse();
        }
    }

    public boolean createHistoryLogs(Long inventoryId, String roomNumber, String equipmentStatus) {
        try {
            String updateUrl = CREATE_HISTORY_LOGS_API_URL;

            System.out.println("Создание лога для оборудования с ID: " + inventoryId);
            System.out.println("Номер помещения: " + roomNumber);
            System.out.println("Статус оборудования" + equipmentStatus);
            System.out.println("URL запроса: " + updateUrl);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ID", inventoryId);
            requestBody.put("Помещение", roomNumber);
            requestBody.put("Статус оборудования", equipmentStatus);
            System.out.println("Тело запроса: " + objectMapper.writeValueAsString(requestBody));
            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    updateUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            System.out.println("Статус ответа: " + response.getStatusCode());

            if (response.getBody() != null) {
                System.out.println("Тело ответа: " + response.getBody().substring(0, Math.min(200, response.getBody().length())));
            }

            return response.getStatusCode().is2xxSuccessful();

        } catch (HttpClientErrorException e) {
            System.out.println("HTTP ошибка: " + e.getStatusCode());
            System.out.println("Тело ошибки: " + e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            System.out.println("Общая ошибка при обновлении помещения: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private JsonHistoryLogsDto createEmptyResponse() {
        JsonHistoryLogsDto empty = new JsonHistoryLogsDto();
        return empty;
    }
}
