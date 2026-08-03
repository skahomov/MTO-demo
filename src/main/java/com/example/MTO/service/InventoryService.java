package com.example.MTO.service;

import com.example.MTO.dto.ImageDto;
import com.example.MTO.dto.InventoryDto;
import com.example.MTO.dto.JsonInventoryDto;
import com.example.MTO.models.AppUserDetails;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.DirectoryNotEmptyException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
public class InventoryService {

    @Value("${nocodb.api-token}")
    private String TOKEN;

    @Value("${nocodb.api-inventory}")
    private String INVENTORY_API_URL;

    @Value("${nocodb.api-patch-inventory}")
    private String PATCH_INVENTORY_API_URL;

    @Value("${nocodb.api-inventory-details}")
    private String INVENTORY_DETAILS_API_URL;

    @Value("${nocodb.base-url}")
    private String BASE_URL;

    @Value("${nocodb.api-upload-url}")
    private String API_UPLOAD_URL;

    @Value("${nocodb.storage-path}")
    private String STORAGE_PATH;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String inventoryFilter;

    @PostConstruct
    public void init() {
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof AppUserDetails) {
                String displayName = ((AppUserDetails) auth.getPrincipal()).getDisplay_name();
                inventoryFilter = "&where=(МОЛ,eq," + displayName + ")";
            } else {
                inventoryFilter = "&where=(МОЛ,eq,)";
            }
        } catch (Exception e) {
            inventoryFilter = "&where=(МОЛ,eq,)";
        }
    }

    public void setInventoryFilter(String username) {
        inventoryFilter = "&where=(МОЛ,eq," + username + ")";
    }

    private String roomNumberFilter;

    public void setRoomNumberFilter(String roomNumber) {
        this.roomNumberFilter = "&where=(Номер аудитории,eq," + roomNumber + ")";
    }

    public String getBASE_URL() {
        return BASE_URL;
    }

    // -------------------------------------------------------
    // Вспомогательный: строка поиска
    // -------------------------------------------------------
    private String buildSearch(String searchValue) {
        return "&where=(" +
                "(Наименование оборудования,like,%" + searchValue + "%)" +
                "~or(Инвентарный номер,like,%" + searchValue + "%)" +
                "~or(Примечания,like,%" + searchValue + "%)" +
                ")";
    }

    // -------------------------------------------------------
    // Вспомогательный: фильтры дат + статус
    //
    // ВАЖНО: статус «Все» (или пустая строка) означает «без фильтра по статусу».
    // Раньше при наличии дат передавался inventoryStatus="Все" прямо в запрос,
    // что давало (Статус оборудования,eq,Все) — несуществующее значение → пустой список.
    // Теперь перед добавлением фильтра проверяем isStatusActive().
    // -------------------------------------------------------
    private boolean isStatusActive(String status) {
        return status != null && !status.trim().isEmpty() && !status.equalsIgnoreCase("Все");
    }

    private String buildFilterParams(
            String inventoryStatus,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            LocalDate writeOffDateFrom,
            LocalDate writeOffDateTo) {

        List<String> parts = new ArrayList<>();

        if (isStatusActive(inventoryStatus))
            parts.add("(Статус оборудования,eq," + inventoryStatus + ")");

        if (startDateFrom != null)
            parts.add("(Дата начала эксплуатации,ge,exactDate," + startDateFrom + ")");
        if (startDateTo != null)
            parts.add("(Дата начала эксплуатации,le,exactDate," + startDateTo + ")");

        if (writeOffDateFrom != null)
            parts.add("(Дата списания,ge,exactDate," + writeOffDateFrom + ")");
        if (writeOffDateTo != null)
            parts.add("(Дата списания,le,exactDate," + writeOffDateTo + ")");

        if (parts.isEmpty()) return null;

        return "&where=(" + String.join("~and", parts) + ")";
    }

    // Нужно ли вообще вызывать buildFilterParams?
    private boolean hasAnyFilter(
            String inventoryStatus,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            LocalDate writeOffDateFrom,
            LocalDate writeOffDateTo) {

        return isStatusActive(inventoryStatus)
                || startDateFrom != null
                || startDateTo   != null
                || writeOffDateFrom != null
                || writeOffDateTo   != null;
    }

    // -------------------------------------------------------
    // API-запросы
    // -------------------------------------------------------

    @Cacheable(value = "inventory", key = "'all'")
    public JsonInventoryDto getAllInventory() {
        return fetchInventory(INVENTORY_API_URL);
    }

    public JsonInventoryDto getAllInventoryWithParameters(
            String search,
            String inventoryStatus,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            LocalDate writeOffDateFrom,
            LocalDate writeOffDateTo) {

        String url = INVENTORY_API_URL + inventoryFilter;
        url = appendSearchAndFilters(url, search, inventoryStatus,
                startDateFrom, startDateTo, writeOffDateFrom, writeOffDateTo);
        return fetchInventory(url);
    }

    public JsonInventoryDto getRoomInventoryWithParameters(
            String search,
            String inventoryStatus,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            LocalDate writeOffDateFrom,
            LocalDate writeOffDateTo) {

        String url = INVENTORY_API_URL + roomNumberFilter;
        url = appendSearchAndFilters(url, search, inventoryStatus,
                startDateFrom, startDateTo, writeOffDateFrom, writeOffDateTo);
        return fetchInventory(url);
    }

    /** Добавляет поиск и/или фильтры к URL. */
    private String appendSearchAndFilters(
            String base,
            String search,
            String inventoryStatus,
            LocalDate startDateFrom,
            LocalDate startDateTo,
            LocalDate writeOffDateFrom,
            LocalDate writeOffDateTo) {

        if (search != null && !search.isEmpty()) {
            base += buildSearch(search);
        }

        if (hasAnyFilter(inventoryStatus, startDateFrom, startDateTo, writeOffDateFrom, writeOffDateTo)) {
            String filterStr = buildFilterParams(inventoryStatus, startDateFrom, startDateTo,
                    writeOffDateFrom, writeOffDateTo);
            if (filterStr != null) base += filterStr;
        }

        return base;
    }

    private JsonInventoryDto fetchInventory(String url) {
        try {
            System.out.println("Делаем запрос к: " + url);

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonInventoryDto> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, JsonInventoryDto.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonInventoryDto result = response.getBody();
                System.out.println("Успешно получено записей: " +
                        (result.getList() != null ? result.getList().size() : 0));
                return result;
            }
            System.out.println("Ошибка от API: " + response.getStatusCode());
        } catch (Exception e) {
            System.out.println("Ошибка при запросе к API: " + e.getMessage());
        }
        return createEmptyResponse();
    }

    // -------------------------------------------------------
    // Детали одной записи
    // -------------------------------------------------------

    public InventoryDto getInventoryDetails(String inventoryId) {
        try {
            String url = INVENTORY_DETAILS_API_URL + inventoryId;
            System.out.println("Делаем запрос к: " + url);

            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<InventoryDto> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, InventoryDto.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody();
            }
        } catch (Exception e) {
            System.out.println("Ошибка при получении детальной информации: " + e.getMessage());
        }
        return null;
    }

    // -------------------------------------------------------
    // Изображения
    // -------------------------------------------------------

    private ImageDto uploadSingleImage(MultipartFile file) {
        try {
            String uploadUrl = BASE_URL + API_UPLOAD_URL;

            HttpHeaders uploadHeaders = new HttpHeaders();
            uploadHeaders.set("xc-token", TOKEN);
            uploadHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);

            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() { return file.getOriginalFilename(); }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);

            HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, uploadHeaders);

            ResponseEntity<String> response = restTemplate.exchange(
                    uploadUrl, HttpMethod.POST, entity, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                System.err.println("Ошибка загрузки файла: " + response.getStatusCode());
                return null;
            }

            List<ImageDto> uploaded = objectMapper.readValue(
                    response.getBody(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ImageDto.class));

            if (uploaded != null && !uploaded.isEmpty()) return uploaded.get(0);

        } catch (Exception e) {
            System.err.println("Ошибка загрузки файла: " + e.getMessage());
        }
        return null;
    }

    public int addImages(Long inventoryId, List<MultipartFile> files) {
        List<ImageDto> newImages = new ArrayList<>();
        int successCount = 0;

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            ImageDto image = uploadSingleImage(file);
            if (image != null) {
                newImages.add(image);
                successCount++;
            }
        }

        if (!newImages.isEmpty()) {
            InventoryDto inventory = getInventoryDetails(String.valueOf(inventoryId));
            List<ImageDto> existingImages = inventory.getImages();
            if (existingImages == null) existingImages = new ArrayList<>();
            existingImages.addAll(newImages);

            Map<String, Object> body = new HashMap<>();
            body.put("Id", inventoryId);
            body.put("Фото", existingImages);

            patchInventory(body);
        }

        return successCount;
    }

    public boolean deleteImages(Long inventoryId, String imageId) {
        try {
            InventoryDto inventory = getInventoryDetails(String.valueOf(inventoryId));

            ImageDto imageToDelete = inventory.getImages().stream()
                    .filter(img -> img.getId().equals(imageId))
                    .findFirst()
                    .orElse(null);

            if (imageToDelete == null) {
                System.err.println("Изображение с ID " + imageId + " не найдено");
                return false;
            }

            deletePhysicalFiles(imageToDelete);

            List<ImageDto> changed = inventory.getImages().stream()
                    .filter(img -> !img.getId().equals(imageId))
                    .collect(Collectors.toList());

            Map<String, Object> body = new HashMap<>();
            body.put("Id", inventoryId);
            body.put("Фото", changed);

            return patchInventory(body);

        } catch (Exception e) {
            System.out.println("Ошибка при удалении фото: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private void deletePhysicalFiles(ImageDto image) {
        if (image.getPath() == null) {
            System.err.println("Путь к файлу не указан, физическое удаление невозможно");
            return;
        }
        try {
            Path storageRoot = Paths.get(STORAGE_PATH).toAbsolutePath().normalize();
            String relativePath = image.getPath().replaceFirst("^download/", "uploads/");
            Path originalFile = storageRoot.resolve(relativePath).normalize();

            if (!originalFile.startsWith(storageRoot)) {
                System.err.println("Ошибка безопасности: путь вне хранилища — " + originalFile);
                return;
            }

            boolean deleted = Files.deleteIfExists(originalFile);
            System.out.println("Оригинал " + (deleted ? "удалён" : "не найден") + ": " + originalFile);

            String thumbnailsRelativePath = relativePath.replaceFirst("^uploads/", "thumbnails/");
            Path thumbnailDir = storageRoot.resolve(thumbnailsRelativePath).normalize();

            if (Files.isDirectory(thumbnailDir)) {
                for (String thumb : new String[]{"card_cover.jpg", "small.jpg", "tiny.jpg"}) {
                    Path thumbFile = thumbnailDir.resolve(thumb);
                    if (Files.deleteIfExists(thumbFile))
                        System.out.println("Миниатюра удалена: " + thumbFile);
                }
                try {
                    if (Files.deleteIfExists(thumbnailDir))
                        System.out.println("Папка миниатюр удалена: " + thumbnailDir);
                } catch (DirectoryNotEmptyException e) {
                    System.out.println("Папка миниатюр не пуста: " + thumbnailDir);
                }
            }

            try {
                Files.deleteIfExists(originalFile.getParent());
            } catch (DirectoryNotEmptyException e) {
                System.out.println("Родительская папка не пуста: " + originalFile.getParent());
            }

        } catch (IOException e) {
            System.err.println("Ошибка при физическом удалении файлов: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------
    // PATCH-запросы к NocoDB
    // -------------------------------------------------------

    @CacheEvict(value = "inventory", allEntries = true)
    private boolean patchInventory(Map<String, Object> body) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("xc-token", TOKEN);
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    PATCH_INVENTORY_API_URL, HttpMethod.PATCH, entity, String.class);

            System.out.println("PATCH статус: " + response.getStatusCode());
            return response.getStatusCode().is2xxSuccessful();

        } catch (HttpClientErrorException e) {
            System.out.println("HTTP ошибка PATCH: " + e.getStatusCode() + " — " + e.getResponseBodyAsString());
            return false;
        } catch (Exception e) {
            System.out.println("Ошибка PATCH: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @CacheEvict(value = "inventory", allEntries = true)
    public boolean updateRoom(Long inventoryId, String newRoomNumber) {
        System.out.println("Обновление аудитории ID=" + inventoryId + " → " + newRoomNumber);
        Map<String, Object> body = new HashMap<>();
        body.put("Id", inventoryId);
        body.put("Номер аудитории", newRoomNumber);
        return patchInventory(body);
    }

    @CacheEvict(value = "inventory", allEntries = true)
    public boolean updateStatus(Long inventoryId, String newInventoryStatus) {
        System.out.println("Обновление статуса ID=" + inventoryId + " → " + newInventoryStatus);
        Map<String, Object> body = new HashMap<>();
        body.put("Id", inventoryId);
        body.put("Статус оборудования", newInventoryStatus);
        return patchInventory(body);
    }

    @CacheEvict(value = "inventory", allEntries = true)
    public boolean updateNotes(Long inventoryId, String newInventoryNotes) {
        System.out.println("Обновление примечаний ID=" + inventoryId + " → " + newInventoryNotes);
        Map<String, Object> body = new HashMap<>();
        body.put("Id", inventoryId);
        body.put("Примечания", newInventoryNotes);
        return patchInventory(body);
    }



    // -------------------------------------------------------
    // Вспомогательные геттеры
    // -------------------------------------------------------

    public String getRoomNumberById(Long inventoryId) {
        InventoryDto d = getInventoryDetails(String.valueOf(inventoryId));
        return d != null ? d.getRoomNumber() : null;
    }

    public String getInventoryStatusById(Long inventoryId) {
        InventoryDto d = getInventoryDetails(String.valueOf(inventoryId));
        return d != null ? d.getInventoryStatus() : null;
    }

    public String getInventoryNotesById(Long inventoryId) {
        InventoryDto d = getInventoryDetails(String.valueOf(inventoryId));
        return d != null ? d.getNotes() : null;
    }

    public boolean isAbleToChange(String username, List<InventoryDto> items) {
        return items.stream().anyMatch(item -> username.equals(item.getMolNum()));
    }

    public boolean isDetailsAbleToChange(String username, InventoryDto inventory) {
        return username.equals(inventory.getMolNum());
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

    public List<String> getAllFilters() {
        return List.of(
                "Статус оборудования",
                "Дата начала эксплуатации",
                "Дата списания"
        );
    }

    private JsonInventoryDto createEmptyResponse() {
        return new JsonInventoryDto();
    }


}
