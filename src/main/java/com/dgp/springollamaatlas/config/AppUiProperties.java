package com.dgp.springollamaatlas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ConfigurationProperties(prefix = "app")
@Component
public class AppUiProperties {

    private Ollama ollama = new Ollama();

    public Ollama getOllama() {
        return ollama;
    }

    public void setOllama(Ollama ollama) {
        this.ollama = ollama;
    }

    public static class Ollama {
        private List<ModelOption> models = new ArrayList<>();
        private List<TemperatureOption> temperatures = new ArrayList<>();

        public List<ModelOption> getModels() {
            return models;
        }

        public void setModels(List<ModelOption> models) {
            this.models = models;
        }

        public List<TemperatureOption> getTemperatures() {
            return temperatures;
        }

        public void setTemperatures(List<TemperatureOption> temperatures) {
            this.temperatures = temperatures;
        }

        public Optional<ModelOption> findModel(String id) {
            return models.stream()
                    .filter(m -> m.getId().equals(id))
                    .findFirst();
        }
    }

    public static class ModelOption {
        private String id;
        private String label;
        private String qInfo = "N/D";

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getQInfo() {
            return qInfo;
        }

        public void setQInfo(String qInfo) {
            this.qInfo = qInfo;
        }
    }

    public static class TemperatureOption {
        private Double value;
        private String label;

        public Double getValue() {
            return value;
        }

        public void setValue(Double value) {
            this.value = value;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }
    }
}