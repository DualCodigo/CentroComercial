package com.dgp.springollamaatlas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PromptForm {

    @NotBlank(message = "El prompt no puede estar vacío")
    @Size(max = 4000, message = "El prompt no puede superar 4000 caracteres")
    private String prompt;

    @NotBlank(message = "Debes elegir un modelo")
    private String modelId;

    @NotNull(message = "Debes elegir una temperatura")
    private Double temperature;

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }
}