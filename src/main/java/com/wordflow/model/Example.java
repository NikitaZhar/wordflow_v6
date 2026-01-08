package com.wordflow.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Example {
    private String id;
    private String deExample;
    private String translateExample;
    private List<String> collocations;
    private List<String> grammarTag = new ArrayList<>();
    private Progress progress;
    private Boolean active;

    public boolean checkUserAnswer(String answer) {
        if (answer == null || answer.isBlank()) return false;
        List<String> blocks = getMaskedBlocks();
        if (blocks.isEmpty()) return false;
        
        String expected = String.join(" ", blocks);
        return answer.trim().equals(expected);
    }
    
//    Пример со скрытыми разделителями, как список подстрок
    @JsonIgnore
    public String[] getExampleWithVisibleKeyword() {
        if (deExample == null) {
            return new String[0];
        }
        return deExample.split("_");
    }
    
//    Пример с экранированными подстроками
    @JsonIgnore
    public String getExampleWithHiddenKeyword() {
        String[] parts = deExample.split("_", -1);
        StringBuilder sb = new StringBuilder();

        for (int index = 0; index < parts.length; index++) {
            if (index % 2 == 0) {
                sb.append(parts[index]);
            } else {
                String trimmed = parts[index].trim();
                if (!trimmed.isEmpty()) {
                    int count = trimmed.split("\\s+").length;
                    sb.append("___ ".repeat(count).trim());
                }
            }
        }
        return sb.toString()
                .replaceAll("\\s+", " ")
                .replaceAll("\\s+([,.;:!?])", "$1")
                .trim();
    }
    
//    Получить маркированные (скрытые) блоки как список
    @JsonIgnore
    private List<String> getMaskedBlocks() {
        if (deExample == null || deExample.isBlank()) return List.of();
        String[] parts = deExample.split("_", -1);
        List<String> blocks = new ArrayList<>();
        for (int i = 1; i < parts.length; i += 2) {
            String block = parts[i].trim();
            if (!block.isEmpty()) blocks.add(block);
        }
        return blocks;
    }

    public String getId() { return id; }
    
    public void setId() {
    	this.id = UUID.randomUUID().toString();
    }
    
    public void setId(String id) {
    	this.id = id;
    }

    public void setExampleProgress(Progress progress) { this.progress = progress; }
    
    public void initExampleProgress() {
    	this.progress = new Progress(0);
    	setActive(false);
    	
    }

    public Boolean isActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public String getDeExample() { return deExample; }
    public void setDeExample(String deExample) { this.deExample = deExample; }

    public String getTranslateExample() { return translateExample; }
    public void setTranslateExample(String translateExample) { this.translateExample = translateExample; }

    public List<String> getCollocations() { return collocations; }
    public void setCollocations(List<String> collocations) { this.collocations = collocations; }

    public List<String> getGrammarTag() {
        return grammarTag;
    }
    
    public void setGrammarTag(List<String> grammarTag) {
        this.grammarTag = grammarTag;
    }
    
    public Progress getProgress() { return progress; }
    
    public void registerExampleProgress(boolean reviewSuccess) {
        if (reviewSuccess) {
            progress.incSuccessCount();
        } else {
            progress.decSuccessCount();
        }
        progress.setLastReviewTime();
        progress.setIntervalToRepeat();
    }
    
    @Override
    public String toString() {
        return "\n * Examples * " +
                "\ndeExample : " + deExample + "\n" +
                "translateExample : " + translateExample + "\n" +
                "collocationsUsed : " + collocations + "\n" +
                "progress : " + progress + "\n" +
                "grammarTags : " + grammarTag + "\n" +
                "active : " + active;
    }
}
