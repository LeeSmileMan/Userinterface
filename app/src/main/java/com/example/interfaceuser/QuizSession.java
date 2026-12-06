package com.example.interfaceuser;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;

// 퀴즈 진행
public class QuizSession implements Serializable {
    private static final long serialVersionUID = 1L;
    public static class Entry implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String word, meaning;
        public Entry(String word, String meaning) { this.word = word; this.meaning = meaning; }
    }
    public static class Question implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String word, answer;
        public final List<String> options;
        Question(Entry entry, List<String> options) {
            word = entry.word; answer = entry.meaning;
            this.options = Collections.unmodifiableList(options);
        }
    }
    private final List<Question> questions = new ArrayList<>();
    private int index, score;
    private int selected = -1;

    public QuizSession(List<Entry> entries, Random random) {
        LinkedHashMap<String, Entry> unique = new LinkedHashMap<>();
        for (Entry entry : entries) {
            if (entry.word == null || entry.meaning == null) continue;
            String word = entry.word.trim(), meaning = entry.meaning.trim();
            if (!word.isEmpty() && !meaning.isEmpty()) unique.putIfAbsent(word, new Entry(word, meaning));
        }
        List<Entry> words = new ArrayList<>(unique.values());
        LinkedHashSet<String> meanings = new LinkedHashSet<>();
        for (Entry entry : words) meanings.add(entry.meaning);
        if (meanings.size() < 4) throw new IllegalArgumentException("서로 다른 단어와 뜻이 네 개 이상 필요합니다.");
        Collections.shuffle(words, random);
        for (int i = 0; i < Math.min(10, words.size()); i++) {
            Entry entry = words.get(i);
            List<String> distractors = new ArrayList<>(meanings);
            distractors.remove(entry.meaning);
            Collections.shuffle(distractors, random);
            List<String> options = new ArrayList<>(distractors.subList(0, 3));
            options.add(entry.meaning);
            Collections.shuffle(options, random);
            questions.add(new Question(entry, options));
        }
    }
    public Question current() { return questions.get(index); }
    public int index() { return index; }
    public int total() { return questions.size(); }
    public int score() { return score; }
    public int selected() { return selected; }
    public boolean finished() { return index >= questions.size(); }
    public void answer(int choice) {
        if (finished() || selected != -1 || choice < 0 || choice >= 4) return;
        selected = choice;
        if (current().options.get(choice).equals(current().answer)) score++;
    }
    public void next() {
        if (finished() || selected == -1) return;
        index++; selected = -1;
    }
}
