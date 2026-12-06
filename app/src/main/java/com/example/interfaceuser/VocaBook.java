package com.example.interfaceuser;

import java.util.List;

public class VocaBook {
    private String shareCode;
    private String title;
    private String authorId;
    private List<WordItem> words;

    public VocaBook() {
    }

    public VocaBook(String shareCode, String title, String authorId, List<WordItem> words) {
        this.shareCode = shareCode;
        this.title = title;
        this.authorId = authorId;
        this.words = words;
    }

    public String getShareCode() {
        return shareCode;
    }

    public void setShareCode(String shareCode) {
        this.shareCode = shareCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public List<WordItem> getWords() {
        return words;
    }

    public void setWords(List<WordItem> words) {
        this.words = words;
    }
}