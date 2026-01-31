package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RoomDto {
    @JsonProperty("Id")
    private Long id;

    @JsonProperty("Номер помещения")
    private String roomNum;

    @JsonProperty("Выдача ключей к помещению")
    private String keyRoom;

    public Long getId() {
        return id;
    }
    public String getRoomNum() {
        return roomNum;
    }
    public String getKeyRoom() {
        return keyRoom;
    }
}
