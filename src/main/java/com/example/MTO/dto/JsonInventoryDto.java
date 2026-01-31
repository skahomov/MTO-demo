package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class JsonInventoryDto {
    @JsonProperty("list")
    private List<InventoryDto> list;

    public List<InventoryDto> getList() {
        return list;
    }
}
