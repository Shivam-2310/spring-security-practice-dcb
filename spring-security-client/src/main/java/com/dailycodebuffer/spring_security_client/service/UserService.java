package com.dailycodebuffer.spring_security_client.service;

import com.dailycodebuffer.spring_security_client.entity.User;
import com.dailycodebuffer.spring_security_client.entity.VerificationToken;
import com.dailycodebuffer.spring_security_client.model.UserModel;

import java.util.Optional;


public interface UserService {

    User registerUser(UserModel userModel);

    void saveVerificationTokenForUser(String token, User user);

    String validateVerificationToken(String token);

    VerificationToken generateNewVerificationToken(String oldToken);

    User findUserByEmail(String email);

    void createPasswordResetTokenForUser(User user, String token);

    String validatePasswordResetToken(String token);

    Optional<User> getUserByPasswordResetToken(String token);

    void changePassword(User user, String newPassword);
}
