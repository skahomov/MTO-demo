package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class InventoryDto {
    @JsonProperty("Id")
    private Long Id;

    @JsonProperty("Наименование оборудования")
    private String inventoryName;

    @JsonProperty("Кол-во (шт.)")
    private Integer quantity;

    @JsonProperty("Инвентарный номер")
    private String inventoryNumber;

    @JsonProperty("Номер аудитории")
    private String roomNumber;

    @JsonProperty("Фото")
    private List<ImageDto> images;

    @JsonProperty("Статус оборудования")
    private String inventoryStatus;

    @JsonProperty("Дата начала эксплуатации")
    private String startDate;

    @JsonProperty("Дата списания")
    private String writeOffDate;

    @JsonProperty("Примечания")
    private String notes;

    @JsonProperty("Аудитории_id")
    private Long roomId;

    @JsonProperty("Аудитории")
    private RoomDto room;

    @JsonProperty("МОЛ_id")
    private Long molId;

    @JsonProperty("МОЛ")
    private MolDto mol;

    @JsonProperty("ФИО")
    private String molFullName;

    public Long getId() {
        return Id;
    }

    public String getInventoryName() {
        return inventoryName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getNotes() {
        return notes;
    }

    public List<ImageDto> getImages() {
        return images;
    }

    public String getInventoryStatus() {
        return inventoryStatus;
    }

    public String getWriteOffDate() {
        return writeOffDate;
    }

    public String getStartDate() {
        return startDate;
    }

    public Long getRoomId() {
        return roomId;
    }

    public RoomDto getRoom() {
        return room;
    }

    public String getDisplayRoomNum() {
        return room.getRoomNum();
    }

    public Long getMolId() {
        return molId;
    }

    public MolDto getMol() {
        return mol;
    }

    public String getMolNum() {
        return mol.getMolNum();
    }

    public String getMolFullName() {
        return mol.getFullName();
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}