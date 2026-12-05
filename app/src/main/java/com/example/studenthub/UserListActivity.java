package com.example.studenthub;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class UserListActivity extends BaseActivity {

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private RecyclerView recyclerViewUsers;
    private TextView tvUserCount, tvEmptyState;
    private TextInputEditText etSearchEmail;
    private UserAdapter userAdapter;
    private List<User> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        setContentView(R.layout.activity_user_list);

        databaseHelper = new DatabaseHelper(this);
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        tvUserCount = findViewById(R.id.tvUserCount);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        etSearchEmail = findViewById(R.id.etSearchEmail);

        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));

        loadUsers("");

        etSearchEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadUsers(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void navigateToHome() {
        Intent intent = new Intent(UserListActivity.this, HomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void loadUsers(String query) {
        if (query.isEmpty()) {
            userList = databaseHelper.getAllUsers();
        } else {
            userList = databaseHelper.searchUsersByEmail(query);
        }

        userAdapter = new UserAdapter(userList);
        recyclerViewUsers.setAdapter(userAdapter);

        int count = userList.size();
        tvUserCount.setText(getResources().getQuantityString(R.plurals.users_count, count, count));

        if (userList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerViewUsers.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerViewUsers.setVisibility(View.VISIBLE);
        }
    }
}
