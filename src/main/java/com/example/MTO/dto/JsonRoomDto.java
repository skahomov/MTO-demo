package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class JsonRoomDto {
    @JsonProperty("list")
    private List<RoomDto> list;

    public List<RoomDto> getList() {
        return list;
    }

    public void setList(List<RoomDto> list) {
        this.list = list;
    }
}
