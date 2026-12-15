package com.example.busloc8.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.busloc8.R;
import com.example.busloc8.dto.UserDto;
import com.example.busloc8.retrofit.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminUsersFragment extends Fragment {

    private static final String ARG_USER_TYPE = "userType";

    private int userType = 1; // 1 = Student, 2 = Driver
    private TextView tvEmptyState;
    private final List<UserDto> userList = new ArrayList<>();
    private UserAdapter adapter;

    public static AdminUsersFragment newInstance(int userType) {
        AdminUsersFragment fragment = new AdminUsersFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_USER_TYPE, userType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userType = getArguments().getInt(ARG_USER_TYPE, 1);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_list, container, false);

        TextView title = view.findViewById(R.id.tvAdminTitle);
        TextView subtitle = view.findViewById(R.id.tvAdminSubtitle);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        RecyclerView recyclerView = view.findViewById(R.id.adminRecyclerView);
        FloatingActionButton fab = view.findViewById(R.id.fabAdminAction);

        String roleLabel = (userType == 2) ? "Drivers" : "Students";
        title.setText("Manage " + roleLabel);
        subtitle.setText("Tap a " + (userType == 2 ? "driver" : "student") + " to edit, or + to add new");

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UserAdapter(userList);
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v -> showUserDialog(null));

        loadUsers();
        return view;
    }

    private void loadUsers() {
        RetrofitClient.getApi(getContext()).getUsers(userType).enqueue(new Callback<List<UserDto>>() {
            @Override
            public void onResponse(Call<List<UserDto>> call, Response<List<UserDto>> response) {
                if (!isAdded()) return;
                if (response.isSuccessful() && response.body() != null) {
                    userList.clear();
                    userList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    tvEmptyState.setText("No " + (userType == 2 ? "drivers" : "students") + " found");
                    tvEmptyState.setVisibility(userList.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    Toast.makeText(getContext(), "Failed to load users: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<UserDto>> call, Throwable t) {
                if (!isAdded()) return;
                Toast.makeText(getContext(), "Connection Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUserDialog(@Nullable UserDto existing) {
        if (getContext() == null) return;
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_user, null);

        EditText etFullName = dialogView.findViewById(R.id.etUserFullName);
        EditText etEmail = dialogView.findViewById(R.id.etUserEmail);
        EditText etPassword = dialogView.findViewById(R.id.etUserPassword);
        EditText etPhone = dialogView.findViewById(R.id.etUserPhone);
        EditText etBus = dialogView.findViewById(R.id.etUserBusNumber);

        boolean isEdit = existing != null;
        if (isEdit) {
            etFullName.setText(existing.getFullName());
            etEmail.setText(existing.getEmail());
            etEmail.setEnabled(false);
            etPassword.setHint("New Password (leave blank to keep)");
            etPhone.setText(existing.getPhone());
            etBus.setText(existing.getAssignedBusNumber());
        }

        String roleSingular = (userType == 2) ? "Driver" : "Student";
        new AlertDialog.Builder(getContext())
                .setTitle(isEdit ? "Edit " + roleSingular : "Add New " + roleSingular)
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etFullName.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    String password = etPassword.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String bus = etBus.getText().toString().trim();

                    if (!isEdit && (email.isEmpty() || password.isEmpty())) {
                        Toast.makeText(getContext(), "Email and password are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    UserDto payload = new UserDto(email, password, name, phone, userType, bus);
                    if (isEdit) {
                        RetrofitClient.getApi(getContext()).updateUser(existing.getId(), payload).enqueue(new Callback<UserDto>() {
                            @Override
                            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                                if (!isAdded()) return;
                                if (response.isSuccessful()) {
                                    Toast.makeText(getContext(), roleSingular + " updated!", Toast.LENGTH_SHORT).show();
                                    loadUsers();
                                } else {
                                    Toast.makeText(getContext(), "Update failed: " + response.code(), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<UserDto> call, Throwable t) {
                                if (!isAdded()) return;
                                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        RetrofitClient.getApi(getContext()).createUser(payload).enqueue(new Callback<UserDto>() {
                            @Override
                            public void onResponse(Call<UserDto> call, Response<UserDto> response) {
                                if (!isAdded()) return;
                                if (response.isSuccessful()) {
                                    Toast.makeText(getContext(), roleSingular + " added!", Toast.LENGTH_SHORT).show();
                                    loadUsers();
                                } else {
                                    Toast.makeText(getContext(), "Could not add: " + response.code(), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<UserDto> call, Throwable t) {
                                if (!isAdded()) return;
                                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteUser(UserDto user) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Delete User")
                .setMessage("Remove " + user.getEmail() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    RetrofitClient.getApi(getContext()).deleteUser(user.getId()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (!isAdded()) return;
                            if (response.isSuccessful()) {
                                Toast.makeText(getContext(), "User removed", Toast.LENGTH_SHORT).show();
                                loadUsers();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private class UserAdapter extends RecyclerView.Adapter<UserAdapter.VH> {
        private final List<UserDto> items;

        UserAdapter(List<UserDto> items) {
            this.items = items;
        }

        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvEmail, tvMeta;
            ImageButton btnDelete;

            VH(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvUserName);
                tvEmail = itemView.findViewById(R.id.tvUserEmail);
                tvMeta = itemView.findViewById(R.id.tvUserMeta);
                btnDelete = itemView.findViewById(R.id.btnDeleteUser);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            UserDto u = items.get(position);
            holder.tvName.setText(u.getFullName() != null && !u.getFullName().isEmpty() ? u.getFullName() : u.getEmail());
            holder.tvEmail.setText(u.getEmail());
            String bus = (u.getAssignedBusNumber() != null && !u.getAssignedBusNumber().isEmpty()) ? u.getAssignedBusNumber() : "-";
            String phone = (u.getPhone() != null && !u.getPhone().isEmpty()) ? u.getPhone() : "-";
            holder.tvMeta.setText("Bus: " + bus + "  |  Phone: " + phone);

            holder.itemView.setOnClickListener(v -> showUserDialog(u));
            holder.btnDelete.setOnClickListener(v -> confirmDeleteUser(u));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }
    }
}
