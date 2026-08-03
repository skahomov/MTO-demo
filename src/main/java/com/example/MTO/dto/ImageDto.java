package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ImageDto {
    @JsonProperty("id")
    private String id;

    @JsonProperty("mimetype")
    private String mimeType;

    @JsonProperty("size")
    private Long size;

    @JsonProperty("width")
    private Integer width;

    @JsonProperty("height")
    private Integer height;

    @JsonProperty("title")
    private String title;

    @JsonProperty("signedPath")
    private String signedPath;

    @JsonProperty("path")
    private String path;

    @JsonProperty("thumbnails")
    private ImageThumbnailsDto thumbnails;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = size;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSignedPath() {
        return signedPath;
    }

    public void setSignedPath(String signedPath) {
        this.signedPath = signedPath;
    }

    public ImageThumbnailsDto getThumbnails() {
        return thumbnails;
    }

    public void setThumbnails(ImageThumbnailsDto thumbnails) {
        this.thumbnails = thumbnails;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}

