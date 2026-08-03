package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ImageThumbnailsDto {
    @JsonProperty("tiny")
    private ImageThumbnailDto tiny;

    @JsonProperty("small")
    private ImageThumbnailDto small;

    @JsonProperty("card_cover")
    private ImageThumbnailDto cardCover;

    public ImageThumbnailDto getTiny() {
        return tiny;
    }

    public void setTiny(ImageThumbnailDto tiny) {
        this.tiny = tiny;
    }

    public ImageThumbnailDto getSmall() {
        return small;
    }

    public void setSmall(ImageThumbnailDto small) {
        this.small = small;
    }

    public ImageThumbnailDto getCardCover() {
        return cardCover;
    }

    public void setCardCover(ImageThumbnailDto cardCover) {
        this.cardCover = cardCover;
    }
}
