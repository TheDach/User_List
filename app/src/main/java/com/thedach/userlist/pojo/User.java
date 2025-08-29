package com.thedach.userlist.pojo;

import androidx.room.Embedded;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

@Entity(tableName = "saved_users")
public class User implements Serializable {

    @PrimaryKey
    @SerializedName("id")
    private int userId;
    @SerializedName("name")
    private String name;
    @SerializedName("username")
    private String username;
    @SerializedName("email")
    private String email;
    @SerializedName("phone")
    private String phone;

    @SerializedName("address")
    @Embedded (prefix = "address_db")
    private Address address;
    @SerializedName("company")
    @Embedded(prefix = "company_db")
    private Company company;

    public User(Address address, Company company, String email, String name, String phone, int userId, String username) {
        this.address = address;
        this.company = company;
        this.email = email;
        this.name = name;
        this.phone = phone;
        this.userId = userId;
        this.username = username;
    }

    public Address getAddress() {
        return address;
    }
    public Company getCompany() {
        return company;
    }
    public String getEmail() {
        return email;
    }
    public String getName() {
        return name;
    }
    public String getPhone() {
        return phone;
    }
    public int getUserId() {
        return userId;
    }
    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return "User{" +
                "address=" + address +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", company=" + company +
                '}';
    }
}
