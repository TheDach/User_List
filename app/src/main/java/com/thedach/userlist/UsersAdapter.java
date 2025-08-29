package com.thedach.userlist;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.thedach.userlist.pojo.User;

import java.util.ArrayList;
import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHoler> {

    private List<User> users = new ArrayList<>();
    private OnUserClickListener onUserClickListener;

    public void setUsers(List<User> users) {
        this.users = users;
        notifyDataSetChanged();
    }

    public void setOnUserClickListener(OnUserClickListener onUserClickListener) {
        this.onUserClickListener = onUserClickListener;
    }

    @NonNull
    @Override
    public UserViewHoler onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(
                R.layout.user_item,
                parent,
                false
        );
        return new UserViewHoler(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHoler holder, int position) {
        User user = users.get(position);

        holder.textViewAvatar.setText(user.getName().substring(0, 1)); // Получаем первую букву имени для аватара
        holder.textViewLabelUser.setText(user.getName());
        holder.textViewLabelEmailUser.setText(user.getEmail());

        // Слушатель клика на каждый View user'а
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onUserClickListener != null) {
                    onUserClickListener.onUserClick(user);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    public static class UserViewHoler extends RecyclerView.ViewHolder {

        private TextView textViewAvatar;
        private TextView textViewLabelUser;
        private TextView textViewLabelEmailUser;

        public UserViewHoler(@NonNull View itemView) {
            super(itemView);

            textViewAvatar = itemView.findViewById(R.id.textViewAvatar);
            textViewLabelUser = itemView.findViewById(R.id.textViewLabelUser);
            textViewLabelEmailUser = itemView.findViewById(R.id.textViewLabelEmailUser);
        }
    }
}
