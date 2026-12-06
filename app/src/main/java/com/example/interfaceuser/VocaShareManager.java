package com.example.interfaceuser;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class VocaShareManager {

    private final FirebaseFirestore db;
    private static final String COLLECTION_NAME = "shared_vocabooks";

    public VocaShareManager() {
        this.db = FirebaseFirestore.getInstance();
    }

    public interface UploadCallback {
        void onSuccess(String shareCode);
        void onFailure(String errorMessage);
    }

    public interface DownloadCallback {
        void onSuccess(VocaBook vocaBook);
        void onNotFound();
        void onFailure(String errorMessage);
    }

    // 단어장 공유
    public void uploadVocaBook(VocaBook vocaBook, UploadCallback callback) {
        String candidateCode = ShareCodeGenerator.generateCode();
        vocaBook.setShareCode(candidateCode);

        DocumentReference docRef = db.collection(COLLECTION_NAME).document(candidateCode);

        db.runTransaction(transaction -> {
            if (transaction.get(docRef).exists()) return false;
            transaction.set(docRef, vocaBook);
            return true;
        }).addOnSuccessListener(created -> {
            if (created) callback.onSuccess(candidateCode);
            else uploadVocaBook(vocaBook, callback);
        }).addOnFailureListener(error -> callback.onFailure("업로드 실패: " + error.getMessage()));
    }

    // 공유 단어장 조회
    public void downloadVocaBook(String inputCode, DownloadCallback callback) {
        if (inputCode == null || inputCode.trim().isEmpty()) {
            callback.onNotFound();
            return;
        }

        String cleanCode = inputCode.trim().toUpperCase();

        db.collection(COLLECTION_NAME).document(cleanCode)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        VocaBook vocaBook = documentSnapshot.toObject(VocaBook.class);
                        if (vocaBook != null) {
                            callback.onSuccess(vocaBook);
                        } else {
                            callback.onFailure("단어장 데이터 변환에 실패했습니다.");
                        }
                    } else {
                        callback.onNotFound();
                    }
                })
                .addOnFailureListener(e -> callback.onFailure("서버 연결 오류: " + e.getMessage()));
    }
}