package com.example.interfaceuser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ShareActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private VocabularyDbHelper db;
    private VocaShareManager shareManager;
    private TextView codeText, resultText;
    private EditText codeInput, titleInput;
    private String currentShareCode = "";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_share);
        db = new VocabularyDbHelper(this);
        codeText = findViewById(R.id.tvResultCode);
        resultText = findViewById(R.id.tvDownloadResult);
        codeInput = findViewById(R.id.etInputCode);
        titleInput = findViewById(R.id.etBookTitle);
        titleInput.setText("");
        titleInput.setHint("공유 제목 (비우면 기존 단어장 이름)");
        if (!com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
            shareManager = new VocaShareManager();
        }
        findViewById(R.id.btnUpload).setOnClickListener(v -> chooseUpload());
        findViewById(R.id.btnDownload).setOnClickListener(v -> download());
        findViewById(R.id.btnCopyCode).setOnClickListener(v -> {
            if (currentShareCode.isEmpty()) return;
            ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE))
                    .setPrimaryClip(ClipData.newPlainText("단어장 코드", currentShareCode));
            toast("코드를 복사했습니다.");
        });
    }

    private boolean ready() {
        if (shareManager != null) return true;
        toast("Firebase 설정이 필요합니다. app 폴더에 google-services.json을 넣어주세요.");
        return false;
    }
    private void busy(boolean value) {
        findViewById(R.id.btnUpload).setEnabled(!value);
        findViewById(R.id.btnDownload).setEnabled(!value);
    }
    private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }
    private boolean alive() { return !isFinishing() && !isDestroyed(); }
    private void fail(String text) {
        runOnUiThread(() -> { if (alive()) { busy(false); toast(text); } });
    }

    private void chooseUpload() {
        if (!ready()) return;
        busy(true);
        executor.execute(() -> {
            try {
                List<VocabularyDbHelper.Wordbook> books = db.getWordbooks();
                runOnUiThread(() -> {
                    if (!alive()) return;
                    busy(false);
                    if (books.isEmpty()) { toast("공유할 단어장이 없습니다."); return; }
                    String[] names = new String[books.size()];
                    for (int i = 0; i < names.length; i++) names[i] = books.get(i).name;
                    new AlertDialog.Builder(this).setTitle("공유할 단어장")
                            .setItems(names, (dialog, index) -> upload(books.get(index)))
                            .setNegativeButton("취소", null).show();
                });
            } catch (RuntimeException error) { fail("단어장을 불러오지 못했습니다."); }
        });
    }
    private void upload(VocabularyDbHelper.Wordbook book) {
        busy(true);
        String entered = titleInput.getText().toString().trim();
        String title = entered.isEmpty() ? book.name : entered;
        executor.execute(() -> {
            try {
                List<WordItem> words = new ArrayList<>();
                for (VocabularyDbHelper.SavedWord word : db.getWords(book.id)) {
                    words.add(new WordItem(word.baseForm, word.partOfSpeech, word.meaning));
                }
                if (words.isEmpty()) { fail("빈 단어장은 공유할 수 없습니다."); return; }
                VocaBook value = new VocaBook(null, title, "", words);
                runOnUiThread(() -> {
                    if (!alive()) return;
                    shareManager.uploadVocaBook(value, new VocaShareManager.UploadCallback() {
                        public void onSuccess(String code) {
                            if (!alive()) return;
                            busy(false); currentShareCode = code;
                            codeText.setText(code); codeInput.setText(code);
                            toast("공유 코드를 만들었습니다.");
                        }
                        public void onFailure(String error) { fail(error); }
                    });
                });
            } catch (RuntimeException error) { fail("공유에 실패했습니다."); }
        });
    }

    private void download() {
        if (!ready()) return;
        String code = codeInput.getText().toString().trim();
        if (!code.matches("[A-Za-z0-9]{6}")) { toast("6자리 공유 코드를 입력해주세요."); return; }
        busy(true);
        shareManager.downloadVocaBook(code, new VocaShareManager.DownloadCallback() {
            public void onSuccess(VocaBook book) {
                if (!alive()) return;
                executor.execute(() -> {
                    try {
                        List<JapaneseWordSplitter.Word> words = new ArrayList<>();
                        if (book.getWords() != null) for (WordItem item : book.getWords()) {
                            if (item == null || item.getBaseForm() == null || item.getBaseForm().trim().isEmpty()) continue;
                            JapaneseWordSplitter.Word word = new JapaneseWordSplitter.Word(
                                    item.getBaseForm().trim(), item.getPartOfSpeech() == null ? "その他" : item.getPartOfSpeech());
                            word.meaning = item.getMeaning() == null ? "" : item.getMeaning();
                            words.add(word);
                        }
                        String title = book.getTitle() == null || book.getTitle().trim().isEmpty()
                                ? "가져온 단어장" : book.getTitle();
                        VocabularyDbHelper.SaveResult result = db.saveNewBook(title, words);
                        runOnUiThread(() -> {
                            if (!alive()) return;
                            busy(false);
                            resultText.setText(result.wordbook.name + " · " + result.addedCount + "개 저장 완료");
                            toast("내 단어장에 저장했습니다.");
                        });
                    } catch (RuntimeException error) { fail("공유 단어장을 저장하지 못했습니다."); }
                });
            }
            public void onNotFound() { fail("존재하지 않는 공유 코드입니다."); }
            public void onFailure(String error) { fail(error); }
        });
    }
    @Override protected void onDestroy() {
        executor.execute(() -> db.close()); executor.shutdown(); super.onDestroy();
    }
}
