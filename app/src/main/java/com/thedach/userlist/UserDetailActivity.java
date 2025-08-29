package com.thedach.userlist;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

public class UserDetailActivity extends AppCompatActivity {

    private static final String EXTRA_USER = "user";

    private TextView textViewAvatarDetail;
    private TextView textViewLabelUserDetail;
    private TextView textViewLabelUsernameDetail;
    private TextView textViewEmailDetail;
    private TextView textViewPhoneDetail;
    private TextView textViewStreetDetail;
    private TextView textViewCityDetail;
    private TextView textViewCompanyDetail;

    private ImageView imageViewSavedStar;
    private Toolbar toolbarDetail;

    private UserDetailViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_detail);

        User user = (User) getIntent().getSerializableExtra(EXTRA_USER);
        viewModel = new ViewModelProvider(this).get(UserDetailViewModel.class);

        initViews();

        setSupportActionBar(toolbarDetail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }



        Drawable starOn = ContextCompat.getDrawable(UserDetailActivity.this, android.R.drawable.star_big_on );
        Drawable starOff = ContextCompat.getDrawable(UserDetailActivity.this, android.R.drawable.star_big_off);
        /**
         * Здесь проверяем наличе SavedUser в базе с помощью LiveData, если оно есть то ставим starOn иначе starOff
         * После того как установили цвет звезды, ставим на нее слушатель клинка, то есть если
         * на starOff нажемт пользователь, то нужно добавить в базу фильм,
         * иначе если starOn и пользователь нажал, удаляем его из базы
         */
        viewModel.getSavedUser(user).observe(this, new Observer<User>() {
            @Override
            public void onChanged(User userFromBD) {
                if (userFromBD == null) {
                    imageViewSavedStar.setImageDrawable(starOff);
                    imageViewSavedStar.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            viewModel.insertUserToSaved(user);
                        }
                    });
                } else {
                    imageViewSavedStar.setImageDrawable(starOn);
                    imageViewSavedStar.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            viewModel.removeUserFromSaved(user);
                        }
                    });
                }
            }
        });

        textViewAvatarDetail.setText(user.getName().substring(0, 1));
        textViewLabelUserDetail.setText(user.getName());
        textViewLabelUsernameDetail.setText(String.format("@%s", user.getUsername()));
        textViewEmailDetail.setText(user.getEmail());
        textViewPhoneDetail.setText(user.getPhone());
        textViewStreetDetail.setText(user.getAddress().getStreet());
        textViewCityDetail.setText(user.getAddress().getCity());
        textViewCompanyDetail.setText(user.getCompany().getName());
    }


    private void initViews() {
        textViewAvatarDetail = findViewById(R.id.textViewAvatarDetail);
        textViewLabelUserDetail = findViewById(R.id.textViewLabelUserDetail);
        textViewLabelUsernameDetail = findViewById(R.id.textViewLabelUsernameDetail);
        textViewEmailDetail = findViewById(R.id.textViewEmailDetail);
        textViewPhoneDetail = findViewById(R.id.textViewPhoneDetail);
        textViewStreetDetail = findViewById(R.id.textViewStreetDetail);
        textViewCityDetail = findViewById(R.id.textViewCityDetail);
        textViewCompanyDetail = findViewById(R.id.textViewCompanyDetail);

        imageViewSavedStar = findViewById(R.id.imageViewSavedStar);
        toolbarDetail = findViewById(R.id.toolbarDetail);
    }

    public static Intent newIntent(Context context, User user) {
        Intent intent = new Intent(context, UserDetailActivity.class);
        intent.putExtra(EXTRA_USER, user);
        return intent;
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