package com.example.interfaceuser;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        View root = inflater.inflate(R.layout.fragment_profile, container, false);
        root.findViewById(R.id.dictionaryInfo).setOnClickListener(view -> showDictionaryInfo());
        return root;
    }

    // 사전 출처
    private void showDictionaryInfo() {
        TextView info = new TextView(requireContext());
        info.setPadding(24, 16, 24, 16);
        info.setText("사전: 한국어 위키낱말사전 기여자\n"
                + "추출 데이터: Kaikki / Wiktextract\n"
                + "https://kaikki.org/kowiktionary/\n"
                + "원문·기여 이력: https://ko.wiktionary.org/\n"
                + "각 단어의 문서 및 역사 탭에서 기여자를 확인할 수 있습니다.\n"
                + "CC BY-SA 4.0: https://creativecommons.org/licenses/by-sa/4.0/\n"
                + "변경: 일본어 표제어·품사·한국어 뜻 추출, 연결 표제어 병합, SQLite 변환.\n"
                + "여러 뜻은 후보 전체이며 문맥상 뜻을 자동 판별하지 않습니다.\n"
                + "사전에 없는 단어는 직접 뜻을 입력할 수 있습니다.");
        android.text.util.Linkify.addLinks(info, android.text.util.Linkify.WEB_URLS);
        info.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        android.widget.ScrollView scroll = new android.widget.ScrollView(requireContext());
        scroll.addView(info);
        new AlertDialog.Builder(requireContext()).setTitle("사전 출처")
                .setView(scroll).setPositiveButton("닫기", null).show();
    }
}
