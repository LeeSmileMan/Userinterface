package com.example.interfaceuser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudyActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private VocabularyDbHelper db;
    private long bookId;
    private String bookName;
    private boolean hideWords, hideMeanings;
    private List<VocabularyDbHelper.SavedWord> words = new ArrayList<>();
    private final WordAdapter adapter = new WordAdapter();
    private ListView list;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_study);
        db = new VocabularyDbHelper(this);
        bookId = getIntent().getLongExtra("bookId", -1);
        bookName = getIntent().getStringExtra("bookName");
        ((TextView) findViewById(R.id.studyTitle)).setText(bookName == null ? "단어장" : bookName);
        findViewById(R.id.studyBack).setOnClickListener(v -> finish());
        findViewById(R.id.studyAdd).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("단어 추가")
                .setItems(new String[]{"수동 추가", "문장으로 추가"}, (dialog, index) -> {
                    Intent intent = new Intent(this, WordbookActivity.class);
                    intent.putExtra("bookId", bookId);
                    intent.putExtra("returnToStudy", true);
                    intent.putExtra("bookName", bookName);
                    intent.putExtra("mode", index == 0 ? "manual" : "sentence");
                    startActivity(intent);
                }).setNegativeButton("취소", null).show());
        list = findViewById(R.id.studyList);
        list.setAdapter(adapter);
        if (state != null) {
            hideWords = state.getBoolean("hideWords");
            hideMeanings = state.getBoolean("hideMeanings");
        }
        CheckBox wordBox = findViewById(R.id.studyHideWords);
        CheckBox meaningBox = findViewById(R.id.studyHideMeanings);
        wordBox.setChecked(hideWords);
        meaningBox.setChecked(hideMeanings);
        wordBox.setOnCheckedChangeListener((button, checked) -> {
            hideWords = checked; adapter.notifyDataSetChanged();
        });
        meaningBox.setOnCheckedChangeListener((button, checked) -> {
            hideMeanings = checked; adapter.notifyDataSetChanged();
        });
    }

    @Override protected void onResume() {
        super.onResume();
        loadWords();
    }

    private void loadWords() {
        executor.execute(() -> {
            try {
                List<VocabularyDbHelper.SavedWord> saved = db.getWords(bookId);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    words = saved;
                    adapter.notifyDataSetChanged();
                    ((TextView) findViewById(R.id.studyCount)).setText("저장된 단어 " + words.size() + "개");
                    TextView empty = findViewById(R.id.studyEmpty);
                    empty.setText("아직 저장된 단어가 없습니다. + 추가로 단어를 넣어주세요.");
                    empty.setVisibility(words.isEmpty() ? View.VISIBLE : View.GONE);
                });
            } catch (RuntimeException error) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    TextView empty = findViewById(R.id.studyEmpty);
                    empty.setText("단어장을 불러오지 못했습니다.");
                    empty.setVisibility(View.VISIBLE);
                    ((TextView) findViewById(R.id.studyCount)).setText("");
                });
            }
        });
    }

    // 단어와 뜻 가리기
    private class WordAdapter extends BaseAdapter {
        @Override public int getCount() { return words.size(); }
        @Override public Object getItem(int position) { return words.get(position); }
        @Override public long getItemId(int position) { return words.get(position).id; }
        @Override public View getView(int position, View row, ViewGroup parent) {
            if (row == null) row = getLayoutInflater().inflate(R.layout.row_study_word, parent, false);
            VocabularyDbHelper.SavedWord word = words.get(position);
            ((TextView) row.findViewById(R.id.rowJapanese)).setText(hideWords ? "••••" : word.baseForm);
            ((TextView) row.findViewById(R.id.rowPos)).setText(partOfSpeech(word.partOfSpeech));
            ((TextView) row.findViewById(R.id.rowMeaning)).setText(hideMeanings ? "••••" :
                    (word.meaning.isEmpty() ? "뜻 없음" : word.meaning));
            return row;
        }
    }

    private String partOfSpeech(String pos) {
        switch (pos == null ? "" : pos) {
            case "名詞": return "명사";
            case "動詞": return "동사";
            case "形容詞": return "형용사";
            case "副詞": return "부사";
            case "助詞": return "조사";
            case "助動詞": return "조동사";
            case "連体詞": return "관형사";
            case "接続詞": return "접속사";
            case "感動詞": return "감탄사";
            case "接頭詞": return "접두사";
            default: return "기타";
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("hideWords", hideWords);
        state.putBoolean("hideMeanings", hideMeanings);
        super.onSaveInstanceState(state);
    }
    @Override protected void onDestroy() {
        executor.execute(() -> db.close());
        executor.shutdown();
        super.onDestroy();
    }
}
