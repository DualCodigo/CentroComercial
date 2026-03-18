package com.dgp.springollamaatlas.service;

import com.dgp.springollamaatlas.config.AppUiProperties;
import com.dgp.springollamaatlas.model.PromptForm;
import com.dgp.springollamaatlas.model.PromptHistory;
import com.dgp.springollamaatlas.repository.PromptHistoryRepository;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OllamaPromptService {

    private final OllamaChatModel chatModel;
    private final PromptHistoryRepository repository;
    private final AppUiProperties appUiProperties;

    public OllamaPromptService(OllamaChatModel chatModel,
                               PromptHistoryRepository repository,
                               AppUiProperties appUiProperties) {
        this.chatModel = chatModel;
        this.repository = repository;
        this.appUiProperties = appUiProperties;
    }

    public PromptHistory askAndSave(PromptForm form) {
        AppUiProperties.ModelOption selectedModel = appUiProperties.getOllama()
                .findModel(form.getModelId())
                .orElseThrow(() -> new IllegalArgumentException("Modelo no permitido: " + form.getModelId()));

        ChatResponse response = chatModel.call(
                new Prompt(
                        form.getPrompt(),
                        OllamaChatOptions.builder()
                                .model(selectedModel.getId())
                                .temperature(form.getTemperature())
                                .build()
                )
        );

        String answer = response.getResult().getOutput().getText();

        PromptHistory history = new PromptHistory();
        history.setPrompt(form.getPrompt());
        history.setResponse(answer);
        history.setModelId(selectedModel.getId());
        history.setModelLabel(selectedModel.getLabel());
        history.setTemperature(form.getTemperature());
        history.setProvider("ollama");
        history.setQInfo(selectedModel.getQInfo() == null ? "N/D" : selectedModel.getQInfo());
        history.setCreatedAt(LocalDateTime.now());

        return repository.save(history);
    }

    public List<PromptHistory> latest() {
        return repository.findTop20ByOrderByCreatedAtDesc();
    }

    public List<AppUiProperties.ModelOption> models() {
        return appUiProperties.getOllama().getModels();
    }

    public List<AppUiProperties.TemperatureOption> temperatures() {
        return appUiProperties.getOllama().getTemperatures();
    }

    public String qInfoForModel(String modelId) {
        return appUiProperties.getOllama()
                .findModel(modelId)
                .map(AppUiProperties.ModelOption::getQInfo)
                .orElse("N/D");
    }
}