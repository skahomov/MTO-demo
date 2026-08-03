package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ImageThumbnailDto {
    @JsonProperty("signedPath")
    private String signedPath;

    public String getSignedPath() {
        return signedPath;
    }

    public void setSignedPath(String signedPath) {
        this.signedPath = signedPath;
    }
}
