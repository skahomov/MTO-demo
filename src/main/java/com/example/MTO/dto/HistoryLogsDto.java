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

    @JsonProperty("Аудитория")
    private String room;

    @JsonProperty("Статус оборудования")
    private String inventoryStatus;

    @JsonProperty("Фото")
    private List<ImageDto> images;
    
    @JsonProperty("Примечания")
    private String notes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLogDate() {
        return logDate;
    }

    public void setLogDate(String logDate) {
        this.logDate = logDate;
    }

    public String getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(String inventoryId) {
        this.inventoryId = inventoryId;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public List<ImageDto> getImages() {
        return images;
    }

    public void setImages(List<ImageDto> images) {
        this.images = images;
    }

    public String getInventoryStatus() {
        return inventoryStatus;
    }

    public void setInventoryStatus(String inventoryStatus) {
        this.inventoryStatus = inventoryStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
