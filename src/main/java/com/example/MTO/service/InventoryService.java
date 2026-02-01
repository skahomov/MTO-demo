package com.example.MTO.service;

import com.example.MTO.dto.InventoryDto;
import com.example.MTO.dto.JsonInventoryDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InventoryService {
    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.api-inventory}")
    private String INVENTORY_API_URL;

    @Value("${nocodb.api-room-inventory-p1}")
    private String ROOM_INVENTORY_API_URL_P1;

    @Value("${nocodb.api-room-inventory-p2}")
    private String ROOM_INVENTORY_API_URL_P2;

    @Value("${nocodb.api-patch-inventory}")
    private String PATCH_INVENTORY_API_URL;

    @Value("${nocodb.api-inventory-details}")
    private String INVENTORY_DETAILS_API_URL;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String inventoryFilter;

    public void setInventoryFilter(String username) {
        inventoryFilter = "&where=(МОЛ,eq," + username + ")";
    }

    private String roomNumberFilter;

    public void setRoomNumberFilter(String roomNumber) {
        this.roomNumberFilter = "&where=(Номер аудитории,eq," + roomNumber + ")";
    }

    public JsonInventoryDto getAllInventory() {
        try {
            String url = INVENTORY_API_URL + inventoryFilter;
            System.out.println("Делаем запрос к: " + url);

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonInventoryDto> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    JsonInventoryDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                System.out.println("Получен ответ от API");
                JsonInventoryDto result = response.getBody();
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

    public JsonInventoryDto getRoomInventory() {
        try {
            String url = INVENTORY_API_URL + roomNumberFilter;
            System.out.println("Делаем запрос к: " + url);

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonInventoryDto> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    JsonInventoryDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                System.out.println("Получен ответ от API");
                JsonInventoryDto result = response.getBody();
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

    /*
    public JsonInventoryDto findAll() {
        try {
            System.out.println("=== НАЧАЛО ЗАПРОСА ===");
            System.out.println("URL: " + API_URL);
            System.out.println("Токен: " + (TOKEN != null ? "установлен" : "отсутствует"));

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // 1. Сначала получим ответ как строку
            ResponseEntity<String> rawResponse = restTemplate.exchange(
                    API_URL,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            System.out.println("=== СЫРОЙ ОТВЕТ ===");
            System.out.println("Статус: " + rawResponse.getStatusCode());
            System.out.println("Заголовки: " + rawResponse.getHeaders());

            String responseBody = rawResponse.getBody();
            System.out.println("Длина ответа: " + (responseBody != null ? responseBody.length() : 0) + " символов");

            // Выведем первые 500 символов для анализа
            if (responseBody != null && responseBody.length() > 0) {
                System.out.println("Первые 500 символов ответа:");
                System.out.println(responseBody.substring(0, Math.min(1500, responseBody.length())));

                if (responseBody.length() > 1500) {
                    System.out.println("... [остальное скрыто]");
                }
            } else {
                System.out.println("Тело ответа пустое!");
            }

            // 2. Попробуем распарсить вручную
            if (responseBody != null && rawResponse.getStatusCode() == HttpStatus.OK) {
                try {
                    // Настроим ObjectMapper для отладки
                    objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                    objectMapper.configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false);
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true);

                    JsonInventoryDto result = objectMapper.readValue(responseBody, JsonInventoryDto.class);

                    System.out.println("=== УСПЕШНЫЙ ПАРСИНГ ===");
                    System.out.println("Получено элементов: " +
                            (result.getList() != null ? result.getList().size() : 0));

                    return result;

                } catch (Exception e) {
                    System.out.println("=== ОШИБКА ПРИ ПАРСИНГЕ ===");
                    System.out.println("Тип ошибки: " + e.getClass().getName());
                    System.out.println("Сообщение: " + e.getMessage());

                    // Выведем структуру JSON для понимания
                    try {
                        Object jsonObject = objectMapper.readValue(responseBody, Object.class);
                        System.out.println("Структура JSON:");
                        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject));
                    } catch (Exception ex) {
                        System.out.println("Не удалось распарсить JSON для отображения структуры");
                    }

                    throw e;
                }
            }

            return createEmptyResponse();

        } catch (Exception e) {
            System.out.println("=== ФИНАЛЬНАЯ ОШИБКА ===");
            e.printStackTrace();
            return createEmptyResponse();
        }
    }
    */

    private JsonInventoryDto createEmptyResponse() {
        JsonInventoryDto empty = new JsonInventoryDto();
        return empty;
    }

    public boolean updateRoom(Long inventoryId, String newRoomNumber) {
        try {
            String updateUrl = PATCH_INVENTORY_API_URL;

            System.out.println("Обновление помещения для записи ID: " + inventoryId);
            System.out.println("Новый номер аудитории: " + newRoomNumber);
            System.out.println("URL запроса: " + updateUrl);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("Id", inventoryId);
            requestBody.put("Номер аудитории", newRoomNumber);
            System.out.println("Тело запроса: " + objectMapper.writeValueAsString(requestBody));
            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    updateUrl,
                    HttpMethod.PATCH,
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
            System.out.println("Общая ошибка при обновлении аудитории: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(Long inventoryId, String newInventoryStatus) {
        try {
            String updateUrl = PATCH_INVENTORY_API_URL;

            System.out.println("Обновление статуса для записи ID: " + inventoryId);
            System.out.println("Новый статус: " + newInventoryStatus);
            System.out.println("URL запроса: " + updateUrl);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("Id", inventoryId);
            requestBody.put("Статус оборудования", newInventoryStatus);
            System.out.println("Тело запроса: " + objectMapper.writeValueAsString(requestBody));
            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    updateUrl,
                    HttpMethod.PATCH,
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
            System.out.println("Общая ошибка при обновлении статуса: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public List<String> getAllStatuses() {
        return List.of(
                "В эксплуатации",
                "В резерве",
                "Под списание",
                "Списано",
                "Сломано",
                "В ремонте"
        );
    }

    public String getRoomNumberById(Long inventoryId) {
        try {
            JsonInventoryDto inventoryData = getAllInventory();

            if (inventoryData.getList() == null) {
                System.out.println("Список инвентаря пуст");
                return null;
            }

            return inventoryData.getList().stream()
                    .filter(item -> inventoryId.equals(item.getId()))
                    .findFirst()
                    .map(InventoryDto::getRoomNumber)
                    .orElse(null);

        } catch (Exception e) {
            System.out.println("Ошибка при получении номера помещения: " + e.getMessage());
            return null;
        }
    }

    public String getInventoryStatusById(Long inventoryId) {
        try {
            JsonInventoryDto inventoryData = getAllInventory();

            if (inventoryData.getList() == null) {
                System.out.println("Список оборудования пуст");
                return null;
            }

            return inventoryData.getList().stream()
                    .filter(item -> inventoryId.equals(item.getId()))
                    .findFirst()
                    .map(InventoryDto::getInventoryStatus)
                    .orElse(null);

        } catch (Exception e) {
            System.out.println("Ошибка при получении статуса оборудования: " + e.getMessage());
            return null;
        }
    }

    public InventoryDto getInventoryDetails(String inventoryId) {
        try {
            String url = INVENTORY_DETAILS_API_URL + inventoryId;
            System.out.println("Делаем запрос к: " + url);

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<InventoryDto> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    InventoryDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                InventoryDto result = response.getBody();

                return result;
            }

        } catch (Exception e) {
            System.out.println("Ошибка при получении детальной информации об оборудовании: " + e.getMessage());
        }

        return null;
    }

    public boolean isAbleToChange(String username, List<InventoryDto> items) {
        return items.stream().anyMatch(item -> username.equals(item.getMolNum()));
    }

    public boolean isDetailsAbleToChange(String username, InventoryDto inventory) {
        return username.equals(inventory.getMolNum());
    }
}