package com.example.interfaceuser;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

// 개인 단어장과 별도로 사용하는 읽기 전용 사전
public class JapaneseDictionary {
    private final Context context;
    private SQLiteDatabase database;
    private static final String FILE_NAME = "japanese_korean_v1.db";

    public JapaneseDictionary(Context context) {
        this.context = context.getApplicationContext();
    }

    private void open() {
        if (database != null) return;
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            File temp = new File(context.getFilesDir(), FILE_NAME + ".tmp");
            try {
                try (InputStream input = context.getAssets().open(FILE_NAME);
                     FileOutputStream output = new FileOutputStream(temp)) {
                    byte[] buffer = new byte[8192];
                    int size;
                    while ((size = input.read(buffer)) != -1) {
                        output.write(buffer, 0, size);
                    }
                }
                if (!temp.renameTo(file)) {
                    throw new IOException("사전 파일 설치 실패");
                }
            } catch (IOException error) {
                temp.delete();
                throw new IllegalStateException("사전을 불러오지 못했습니다.", error);
            }
        }
        database = SQLiteDatabase.openDatabase(
                file.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
    }

    public synchronized String findMeaning(String baseForm, String partOfSpeech) {
        open();

        StringBuilder meanings = new StringBuilder();

        // 품사와 관계없이 기본형으로 검색
        try (Cursor cursor = database.rawQuery(
                "SELECT DISTINCT meaning FROM dictionary WHERE word = ? ORDER BY meaning",
                new String[]{baseForm})) {

            while (cursor.moveToNext()) {
                String meaning = cursor.getString(0);

                if (meaning == null || meaning.isEmpty()) {
                    continue;
                }

                if (meanings.length() > 0) {
                    meanings.append("; ");
                }

                meanings.append(meaning);
            }
        }

        return meanings.toString();
    }

    public synchronized void close() {
        if (database != null) {
            database.close();
            database = null;
        }
    }
}
