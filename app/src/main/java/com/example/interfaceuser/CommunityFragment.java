package com.example.interfaceuser;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;

public class CommunityFragment extends Fragment {
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle state) {
        View view = inflater.inflate(R.layout.fragment_community, container, false);
        view.findViewById(R.id.openShare).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ShareActivity.class)));
        return view;
    }
}
