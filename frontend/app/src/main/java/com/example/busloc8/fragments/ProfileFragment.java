package com.example.busloc8.fragments;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.busloc8.R;
import com.example.busloc8.utils.SessionManager;

public class ProfileFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        if (getContext() != null) {
            SharedPreferences sp = getContext().getSharedPreferences("Users", MODE_PRIVATE);
            String fullName = sp.getString("fullName", "");
            String email = sp.getString("email", sp.getString("userName", "User"));
            String bus = sp.getString("AssignedBus", "-");
            int userType = sp.getInt("UserType", 1);

            if (fullName == null || fullName.isEmpty()) {
                fullName = email;
            }

            TextView tvHeaderName = v.findViewById(R.id.tvProfileHeaderName);
            TextView tvHeaderSub = v.findViewById(R.id.tvProfileHeaderSub);
            TextView tvName = v.findViewById(R.id.tvProfileName);
            TextView tvRoleLabel = v.findViewById(R.id.tvProfileRoleLabel);
            TextView tvEmail = v.findViewById(R.id.tvProfileEmail);
            TextView tvBus = v.findViewById(R.id.tvProfileBusNo);

            if (tvHeaderName != null) tvHeaderName.setText(fullName);
            if (tvHeaderSub != null) tvHeaderSub.setText(email);
            if (tvName != null) tvName.setText(fullName);
            if (tvRoleLabel != null) {
                if (userType == 3) tvRoleLabel.setText("Admin Email");
                else if (userType == 2) tvRoleLabel.setText("Driver Email");
                else tvRoleLabel.setText("Student Email");
            }
            if (tvEmail != null) tvEmail.setText(email);
            if (tvBus != null) tvBus.setText(userType == 3 ? "All Buses" : bus);
        }

        ImageButton logoutBtn = v.findViewById(R.id.LogoutBtn);
        View logoutRow = v.findViewById(R.id.logout);

        View.OnClickListener logoutClickListener = view -> showLogoutDialog();
        if (logoutBtn != null) logoutBtn.setOnClickListener(logoutClickListener);
        if (logoutRow != null) logoutRow.setOnClickListener(logoutClickListener);

        return v;
    }

    private void showLogoutDialog() {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setMessage("Are you sure you want to Logout?")
                .setPositiveButton("Yes", (dialogInterface, i) -> {
                    SessionManager.logout(getContext());
                    if (getActivity() != null) {
                        getActivity().finish();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }
}
