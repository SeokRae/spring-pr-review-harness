package com.example.prreview.user;

public final class UserFixture {

    private UserFixture() {
    }

    public static User user(String email, String name) {
        return new User(email, name);
    }
}
