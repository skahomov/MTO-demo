package com.example.MTO.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MolDto {
    @JsonProperty("Id")
    private Long id;

    @JsonProperty("Номер МОЛ")
    private String molNum;

    @JsonProperty("ФИО")
    private String fullName;

    @JsonProperty("Корпоративная почта")
    private String email;

    @JsonProperty("Примечания")
    private String notes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMolNum() {
        return molNum;
    }

    public void setMolNum(String molNum) {
        this.molNum = molNum;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
