package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class HistoryLogsDto {
    @JsonProperty("Id")
    private Long id;

    @JsonProperty("Дата изменения")
    private String logDate;

    @JsonProperty("ID")
    private String inventoryId;

    @JsonProperty("Помещение")
    private String room;

    @JsonProperty("Фото")
    private List<PhotoDto> photos;

    @JsonProperty("Статус оборудования")
    private String equipmentStatus;

    @JsonProperty("Примечания")
    private String notes;
}
