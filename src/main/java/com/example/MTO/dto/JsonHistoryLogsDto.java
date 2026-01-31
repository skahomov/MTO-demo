package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class JsonHistoryLogsDto {
    @JsonProperty("list")
    private List<HistoryLogsDto> list;

    public List<HistoryLogsDto> getList() {
        return list;
    }
}
