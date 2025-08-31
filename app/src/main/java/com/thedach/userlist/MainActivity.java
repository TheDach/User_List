package com.thedach.userlist;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.thedach.userlist.pojo.User;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private TextView textViewError;
    private SwipeRefreshLayout swipeRefreshLayoutMain;
    private RecyclerView recyclerViewUsers;
    private FloatingActionButton floatingActionButtonRefresh;
    private LinearLayout linearLayoutProgressFooter;
    private Toolbar toolbarMain;

    private UsersAdapter usersAdapter;
    private MainViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setSupportActionBar(toolbarMain);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        usersAdapter = new UsersAdapter();
        recyclerViewUsers.setAdapter(usersAdapter);

        viewModel.loadUsers();
        viewModel.getUsers().observe(this, new Observer<List<User>>() {
            @Override
            public void onChanged(List<User> users) {
                usersAdapter.setUsers(users);
                Log.d(TAG, users.get(1).toString());
            }
        });

        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                if (isLoading) {
                    linearLayoutProgressFooter.setVisibility(View.VISIBLE);
                } else {
                    linearLayoutProgressFooter.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getErrorMassage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String errorMassage) {
                if (errorMassage != null) {
                    textViewError.setText(errorMassage);
                    textViewError.setVisibility(View.VISIBLE);
                } else {
                    textViewError.setVisibility(View.GONE);
                }
            }
        });

        usersAdapter.setOnUserClickListener(new UsersAdapter.OnUserClickListener() {
            @Override
            public void onUserClick(User user) {
                startActivity(UserDetailActivity.newIntent(MainActivity.this, user));
            }
        });

        swipeRefreshLayoutMain.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                viewModel.loadUsers();
                swipeRefreshLayoutMain.setRefreshing(false);
            }
        });

        floatingActionButtonRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.loadUsers();
            }
        });

    }

    private void initViews() {
        textViewError = findViewById(R.id.textViewError);
        swipeRefreshLayoutMain = findViewById(R.id.swipeRefreshLayoutMain);
        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        floatingActionButtonRefresh = findViewById(R.id.floatingActionButtonRefresh);
        linearLayoutProgressFooter = findViewById(R.id.linearLayoutProgressFooter);
        toolbarMain = findViewById(R.id.toolbarMain);
    }


    public static Intent newIntent(Context context) {
        return new Intent(context, MainActivity.class);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.itemSavedUsers)
        {
            startActivity(SavedUsersActivity.newIntent(this));
        }
        return super.onOptionsItemSelected(item);
    }
}