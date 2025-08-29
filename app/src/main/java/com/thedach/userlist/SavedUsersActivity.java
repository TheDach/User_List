package com.thedach.userlist;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.thedach.userlist.pojo.User;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SavedUsersActivity extends AppCompatActivity {

    private RecyclerView recyclerViewSavedUsers;
    private Toolbar toolbarSaved;

    private SavedUsersViewModel viewModel;
    private UsersAdapter usersAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_users);

        initViews();
        viewModel = new ViewModelProvider(this).get(SavedUsersViewModel.class);

        setSupportActionBar(toolbarSaved);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        usersAdapter = new UsersAdapter();
        recyclerViewSavedUsers.setAdapter(usersAdapter);

        viewModel.getUsers().observe(this, new Observer<List<User>>() {
            @Override
            public void onChanged(List<User> usersFromDB) {
                usersAdapter.setUsers(usersFromDB);
            }
        });

        usersAdapter.setOnUserClickListener(new UsersAdapter.OnUserClickListener() {
            @Override
            public void onUserClick(User user) {
                startActivity(UserDetailActivity.newIntent(SavedUsersActivity.this, user));
            }
        });



    }



    private void initViews() {
        toolbarSaved = findViewById(R.id.toolbarSaved);
        recyclerViewSavedUsers = findViewById(R.id.recyclerViewSavedUsers);
    }

    public static Intent newIntent(Context context) {
        return new Intent(context, SavedUsersActivity.class);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem itemSavedUsers = menu.findItem(R.id.itemSavedUsers);
        itemSavedUsers.setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }
}