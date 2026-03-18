package com.dgp.springollamaatlas.controller;

import com.dgp.springollamaatlas.config.AppUiProperties;
import com.dgp.springollamaatlas.model.PromptForm;
import com.dgp.springollamaatlas.model.PromptHistory;
import com.dgp.springollamaatlas.service.OllamaPromptService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class PromptController {

    private final OllamaPromptService service;

    public PromptController(OllamaPromptService service) {
        this.service = service;
    }

    @GetMapping("/ollama")
    public String index(Model model) {
        PromptForm form = new PromptForm();
        applyDefaults(form);
        fillModel(model, form, null, null);
        return "ollama";
    }

    @PostMapping("/ollama/ask")
    public String ask(@Valid @ModelAttribute("promptForm") PromptForm form,
                      BindingResult bindingResult,
                      Model model) {

        if (bindingResult.hasErrors()) {
            fillModel(model, form, null, null);
            return "ollama";
        }

        try {
            PromptHistory saved = service.askAndSave(form);

            PromptForm freshForm = new PromptForm();
            freshForm.setModelId(form.getModelId());
            freshForm.setTemperature(form.getTemperature());

            fillModel(model, freshForm, saved, null);
            return "ollama";
        } catch (Exception ex) {
            fillModel(model, form, null, "No se pudo consultar Ollama: " + ex.getMessage());
            return "ollama";
        }
    }

    private void fillModel(Model model, PromptForm form, PromptHistory lastResult, String errorMessage) {
        applyDefaults(form);

        List<AppUiProperties.ModelOption> models = service.models();
        List<AppUiProperties.TemperatureOption> temperatures = service.temperatures();

        model.addAttribute("promptForm", form);
        model.addAttribute("models", models);
        model.addAttribute("temperatures", temperatures);
        model.addAttribute("history", service.latest());
        model.addAttribute("lastResult", lastResult);
        model.addAttribute("errorMessage", errorMessage);
        model.addAttribute("selectedQInfo", service.qInfoForModel(form.getModelId()));
    }

    private void applyDefaults(PromptForm form) {
        if (form.getModelId() == null && !service.models().isEmpty()) {
            form.setModelId(service.models().get(0).getId());
        }

        if (form.getTemperature() == null && !service.temperatures().isEmpty()) {
            form.setTemperature(0.6);
        }
    }
}