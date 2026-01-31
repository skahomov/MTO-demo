package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class JsonMolDto {
    @JsonProperty("list")
    private List<MolDto> list;

    public List<MolDto> getList() {
        return list;
    }
}
