package com.example.interfaceuser;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private VocabularyDbHelper db;
    private QuizSession session;
    private TextView progress, japanese, feedback;
    private ProgressBar progressBar;
    private Button next;
    private final Button[] options = new Button[4];

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_quiz);
        db = new VocabularyDbHelper(this);
        progress = findViewById(R.id.quizProgress);
        progressBar = findViewById(R.id.quizProgressBar);
        japanese = findViewById(R.id.quizJapanese);
        feedback = findViewById(R.id.quizFeedback);
        next = findViewById(R.id.quizNext);
        String name = getIntent().getStringExtra("bookName");
        ((TextView) findViewById(R.id.quizBookName)).setText(name == null ? "뜻 맞추기" : name);
        findViewById(R.id.quizBack).setOnClickListener(v -> finish());
        int[] ids = {R.id.quizOption1, R.id.quizOption2, R.id.quizOption3, R.id.quizOption4};
        for (int i = 0; i < ids.length; i++) {
            final int choice = i;
            options[i] = findViewById(ids[i]);
            options[i].setOnClickListener(v -> {
                if (session == null) return;
                session.answer(choice); render();
            });
        }
        next.setOnClickListener(v -> {
            if (session == null || session.finished()) { finish(); return; }
            session.next(); render();
        });
        if (state != null) session = (QuizSession) state.getSerializable("quizSession");
        if (session != null) render(); else loadQuiz();
    }

    private void loadQuiz() {
        japanese.setText("준비 중…");
        setOptionsVisible(false);
        next.setVisibility(View.GONE);
        long id = getIntent().getLongExtra("bookId", -1);
        executor.execute(() -> {
            try {
                List<QuizSession.Entry> entries = new ArrayList<>();
                for (VocabularyDbHelper.SavedWord word : db.getWords(id)) {
                    entries.add(new QuizSession.Entry(word.baseForm, word.meaning));
                }
                QuizSession loaded = new QuizSession(entries, new Random());
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    session = loaded; render();
                });
            } catch (IllegalArgumentException error) {
                showError("서로 다른 단어와 뜻이 네 개 이상 필요합니다.\n뜻이 없는 단어는 퀴즈에서 제외됩니다.");
            } catch (RuntimeException error) {
                showError("단어장을 불러오지 못했습니다. 잠시 후 다시 시도해주세요.");
            }
        });
    }

    // 정답 표시
    private void render() {
        progressBar.setMax(session.total());
        progressBar.setProgress(session.finished() ? session.total() : session.index());
        if (session.finished()) {
            progress.setText("복습 완료");
            ((TextView) findViewById(R.id.quizWordLabel)).setText("정답 수");
            findViewById(R.id.quizPrompt).setVisibility(View.GONE);
            japanese.setText(session.score() + " / " + session.total());
            feedback.setText("총 " + session.total() + "문제 중 " + session.score() + "개를 맞혔어요.");
            feedback.setVisibility(View.VISIBLE);
            setOptionsVisible(false);
            next.setText("퀴즈 마치기"); next.setVisibility(View.VISIBLE);
            return;
        }
        QuizSession.Question question = session.current();
        progress.setText((session.index() + 1) + " / " + session.total());
        japanese.setText(question.word);
        boolean answered = session.selected() >= 0;
        setOptionsVisible(true);
        for (int i = 0; i < options.length; i++) {
            Button option = options[i];
            String meaning = question.options.get(i);
            boolean correct = meaning.equals(question.answer);
            boolean chosen = session.selected() == i;
            option.setText((i + 1) + ".  " + meaning + (answered && correct ? "  ✓ 정답" : answered && chosen ? "  ✕ 선택" : ""));
            option.setContentDescription(option.getText());
            option.setBackgroundResource(answered && correct ? R.drawable.answer_correct :
                    answered && chosen ? R.drawable.answer_wrong : R.drawable.card_white);
            option.setTextColor(android.graphics.Color.rgb(23, 32, 23));
            option.setEnabled(!answered);
            option.setAlpha(1f);
        }
        feedback.setVisibility(answered ? View.VISIBLE : View.GONE);
        if (answered) {
            boolean correct = question.options.get(session.selected()).equals(question.answer);
            feedback.setText(correct ? "정답이에요!" : "정답은 ‘" + question.answer + "’입니다.");
            feedback.announceForAccessibility(feedback.getText());
        }
        next.setText(session.index() + 1 == session.total() ? "결과 보기" : "다음 문제");
        next.setVisibility(answered ? View.VISIBLE : View.GONE);
    }

    private void setOptionsVisible(boolean visible) {
        for (Button button : options) button.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
    private void showError(String text) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            ((TextView) findViewById(R.id.quizWordLabel)).setText("안내");
            findViewById(R.id.quizPrompt).setVisibility(View.GONE);
            japanese.setText("아직 준비가 필요해요");
            japanese.setTextSize(24);
            feedback.setText(text); feedback.setVisibility(View.VISIBLE);
            progress.setText("");
            next.setText("돌아가기"); next.setVisibility(View.VISIBLE);
        });
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        if (session != null) state.putSerializable("quizSession", session);
        super.onSaveInstanceState(state);
    }
    @Override protected void onDestroy() {
        executor.execute(() -> db.close());
        executor.shutdown();
        super.onDestroy();
    }
}
