package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PhotoDto {
    @JsonProperty("mimetype")
    private String mimeType;

    @JsonProperty("size")
    private Long size;

    @JsonProperty("title")
    private String title;

    @JsonProperty("path")
    private String path;

    @JsonProperty("icon")
    private String icon;

    public String getMimeType() {
        return mimeType;
    }

    public Long getSize() {
        return size;
    }

    public String getTitle() {
        return title;
    }

    public String getPath() {
        return path;
    }

    public String getIcon() {
        return icon;
    }
}
