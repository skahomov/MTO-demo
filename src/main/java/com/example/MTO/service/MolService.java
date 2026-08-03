package com.example.MTO.service;

import com.example.MTO.dto.JsonMolDto;
import com.example.MTO.dto.MolDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class MolService {
    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.api-mol}")
    private String MOL_API;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Cacheable(value = "mols", key = "'all'")
    public JsonMolDto getAllMols() {
        try {
            System.out.println("Делаем запрос к: " + MOL_API);

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonMolDto> response = restTemplate.exchange(
                    MOL_API,
                    HttpMethod.GET,
                    entity,
                    JsonMolDto.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                System.out.println("Получен ответ от API");
                JsonMolDto result = response.getBody();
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

    private JsonMolDto createEmptyResponse() {
        JsonMolDto empty = new JsonMolDto();
        return empty;
    }

    public Long getIdByEmail(String email) {
        try {
            if (email == null || email.trim().isEmpty()) {
                return null;
            }

            JsonMolDto allMols = this.getAllMols();
            List<MolDto> molList = allMols.getList();

            if (molList == null || molList.isEmpty()) {
                return null;
            }

            for (MolDto mol : molList) {
                if (email.equalsIgnoreCase(mol.getEmail())) {
                    return mol.getId();
                }
            }

            return null;

        } catch (Exception e) {
            System.out.println("Ошибка при поиске MOL по email '" + email + "': " + e.getMessage());
            return null;
        }
    }
}
