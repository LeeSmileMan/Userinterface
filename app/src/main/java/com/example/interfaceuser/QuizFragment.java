package com.example.interfaceuser;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuizFragment extends Fragment {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private VocabularyDbHelper db;
    private View root;
    private AlertDialog activeDialog;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new VocabularyDbHelper(requireContext());
    }
    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        root = inflater.inflate(R.layout.fragment_quiz, container, false);
        root.findViewById(R.id.btnQuizType1).setOnClickListener(v -> chooseBook());
        return root;
    }

    // 퀴즈 단어장 선택
    private void chooseBook() {
        View current = root;
        current.findViewById(R.id.btnQuizType1).setEnabled(false);
        executor.execute(() -> {
            try {
                List<VocabularyDbHelper.Wordbook> books = db.getWordbooks();
                current.post(() -> {
                    if (!isAdded() || root != current) return;
                    current.findViewById(R.id.btnQuizType1).setEnabled(true);
                    if (books.isEmpty()) { toast("단어장을 먼저 만들어주세요."); return; }
                    String[] names = new String[books.size()];
                    for (int i = 0; i < names.length; i++) names[i] = books.get(i).name;
                    activeDialog = new AlertDialog.Builder(requireContext()).setTitle("퀴즈 단어장")
                            .setItems(names, (d, n) -> {
                                Intent intent = new Intent(requireContext(), QuizActivity.class);
                                intent.putExtra("bookId", books.get(n).id);
                                intent.putExtra("bookName", books.get(n).name);
                                startActivity(intent);
                            }).setNegativeButton("취소", null).show();
                });
            } catch (RuntimeException e) {
                current.post(() -> {
                    if (!isAdded() || root != current) return;
                    current.findViewById(R.id.btnQuizType1).setEnabled(true);
                    toast("단어장을 불러오지 못했습니다.");
                });
            }
        });
    }
    private void toast(String text) { Toast.makeText(requireContext(), text, Toast.LENGTH_SHORT).show(); }
    @Override public void onDestroyView() {
        if (activeDialog != null) activeDialog.dismiss();
        root = null; super.onDestroyView();
    }
    @Override public void onDestroy() {
        executor.execute(() -> db.close());
        executor.shutdown(); super.onDestroy();
    }
}
