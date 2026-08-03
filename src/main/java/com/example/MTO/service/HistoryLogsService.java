package com.example.MTO.service;

import com.example.MTO.dto.JsonHistoryLogsDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class HistoryLogsService {
    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.api-history-logs}")
    private String HISTORY_LOGS_API_URL;

    @Value("${nocodb.api-create-history-logs}")
    private String CREATE_HISTORY_LOGS_API_URL;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String historyLogsFilter;

    public void setHistoryLogsFilter(String inventoryId) {
        this.historyLogsFilter = "&where=(ID,eq," + inventoryId + ")";
    }

    public JsonHistoryLogsDto getHistoryLogsByInventoryId() {

        try {
            String url = HISTORY_LOGS_API_URL + historyLogsFilter;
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

    public boolean createHistoryLogs(
            Long inventoryId,
            String roomNumber,
            String inventoryStatus,
            String notes) {

        try {
            String updateUrl = CREATE_HISTORY_LOGS_API_URL;

            System.out.println("Создание лога для оборудования с ID: " + inventoryId +
                    "\nНомер аудитории: " + roomNumber +
                    "\nСтатус оборудования: " + inventoryStatus +
                    "\nПримечания: " + notes +
                    "\nURL запроса: " + updateUrl);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ID", inventoryId);
            requestBody.put("Аудитория", roomNumber);
            requestBody.put("Статус оборудования", inventoryStatus);
            requestBody.put("Примечания", notes);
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
        return new JsonHistoryLogsDto();
    }
}
