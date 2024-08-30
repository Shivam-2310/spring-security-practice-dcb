package com.dailycodebuffer.spring_security_client.controller;

import com.dailycodebuffer.spring_security_client.entity.User;
import com.dailycodebuffer.spring_security_client.entity.VerificationToken;
import com.dailycodebuffer.spring_security_client.event.RegistrationCompleteEvent;
import com.dailycodebuffer.spring_security_client.model.PasswordModel;
import com.dailycodebuffer.spring_security_client.model.UserModel;
import com.dailycodebuffer.spring_security_client.repository.VerificationTokenRepository;
import com.dailycodebuffer.spring_security_client.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
public class RegistrationController {

    @Autowired
    private UserService userService;

    @Autowired
    private ApplicationEventPublisher publisher;
    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    @PostMapping("/register")
    public String registerUser(@RequestBody UserModel userModel, final HttpServletRequest request) {
        User user = userService.registerUser(userModel);
        publisher.publishEvent(new RegistrationCompleteEvent(user,applicationUrl(request)));
        return "success";
    }



    @GetMapping("/verifyRegistration")
    public String verifyRegistration(@RequestParam("token") String token){
        String result = userService.validateVerificationToken(token);
        if(result.equalsIgnoreCase("valid")){
            return "User Verifies Successfully";
    }
        return "Bad User";

    }

    @GetMapping("/resendVerifyToken")
    public String resendVerificationToken(@RequestParam("token") String oldToken, HttpServletRequest request){
        VerificationToken verificationToken
                = userService.generateNewVerificationToken(oldToken);
        User user = verificationToken.getUser();
        resendVerificationTokenMail(user,applicationUrl(request), verificationToken);
        return "Success";
    }

    private void resendVerificationTokenMail(User user, String applicationUrl, VerificationToken verificationToken)
    {String url = applicationUrl+"/verifyRegistration?token="+verificationToken.getToken();
        log.info("click " + url);
    }

    private String applicationUrl(HttpServletRequest request) {
        return "http://"+request.getServerName()+":"+request.getServerPort()+request.getContextPath();
    }


    @PostMapping("/resetPassword")
    public String resetPassword(@RequestBody PasswordModel passwordModel, HttpServletRequest request) {
        User user = userService.findUserByEmail(passwordModel.getEmail());
        String url = "";
        if(user!=null){
            String token = UUID.randomUUID().toString();
            userService.createPasswordResetTokenForUser(user,token);
            url=passwordResetTokenMail(user, applicationUrl(request), token);
        }
        return url;
    }

    @PostMapping("/savePassword")
    public String savePassword(@RequestParam("token") String token,
                               @RequestBody PasswordModel passwordModel) {
            String result = userService.validatePasswordResetToken(token);
            if(!result.equalsIgnoreCase("valid")){
                return "Invalid token";
            }

            Optional<User> user = userService.getUserByPasswordResetToken(token);
            if(user.isPresent()){
                userService.changePassword(user.get(), passwordModel.getNewPassword());
                return "Password reset succesfully";
            }else{
                return "Invalid token";
            }
        }
    private String passwordResetTokenMail(User user, String applicationUrl, String token) {
        String url = applicationUrl+"/savePassword?token="+token;
        log.info("click " + url);
        return url;
    }
}
