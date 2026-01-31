package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class InventoryDto {
    @JsonProperty("Id")
    private Long Id;

    @JsonProperty("Наименование имущества")
    private String inventoryName;

    @JsonProperty("Кол-во (шт.)")
    private Integer quantity;

    @JsonProperty("Инвентарный №")
    private String inventoryNumber;

    @JsonProperty("№ помещения")
    private String roomNumber;

    @JsonProperty("Примечания")
    private String notes;

    @JsonProperty("Фото")
    private List<PhotoDto> photos;

    @JsonProperty("Статус оборудования")
    private String equipmentStatus;

    @JsonProperty("Дата списания")
    private String writeOffDate;

    @JsonProperty("Дата начала эксплуатации")
    private String startDate;

    @JsonProperty("Помещения_id")
    private Long roomId;

    @JsonProperty("Помещения")
    private RoomDto room;

    public Long getId() { return Id; }
    public String getInventoryName() { return inventoryName; }
    public Integer getQuantity() { return quantity; }
    public String getInventoryNumber() { return inventoryNumber; }
    public String getRoomNumber() { return roomNumber; }
    public String getNotes() { return notes; }
    public List<PhotoDto> getPhotos() { return photos; }
    public String getEquipmentStatus() { return equipmentStatus; }
    public String getWriteOffDate() { return writeOffDate; }
    public String getStartDate() { return startDate; }
    public Long getRoomId() {
        return roomId;
    }
    public RoomDto getRoom() {
        return room;
    }
    public String getDisplayRoom() {
        return room.getRoomNum();
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}