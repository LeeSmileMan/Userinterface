package com.example.interfaceuser;

public class WordItem {
    private String baseForm;
    private String partOfSpeech;
    private String meaning;

    public WordItem() {
    }

    public WordItem(String baseForm, String partOfSpeech, String meaning) {
        this.baseForm = baseForm;
        this.partOfSpeech = partOfSpeech;
        this.meaning = meaning;
    }

    public String getBaseForm() {
        return baseForm;
    }

    public void setBaseForm(String baseForm) {
        this.baseForm = baseForm;
    }

    public String getPartOfSpeech() {
        return partOfSpeech;
    }

    public void setPartOfSpeech(String partOfSpeech) {
        this.partOfSpeech = partOfSpeech;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }
}