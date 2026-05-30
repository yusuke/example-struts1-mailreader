/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.struts.apps.mailreader.web;

import org.apache.struts.apps.mailreader.Constants;
import org.apache.struts.apps.mailreader.dao.User;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.apache.struts.apps.mailreader.web.form.RegistrationForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.SmartValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

/**
 * Provides an Edit method for retrieving an existing user and a Save method for
 * updating or inserting a user, replacing the Struts {@code RegistrationAction}.
 */
@Controller
public class RegistrationController {

    private final UserDatabase userDatabase;
    private final SmartValidator validator;

    public RegistrationController(UserDatabase userDatabase, SmartValidator validator) {
        this.userDatabase = userDatabase;
        this.validator = validator;
    }

    /**
     * Retrieve the User object to edit (or an empty form for a new user) and
     * set a transactional token to later detect multiple Save commands.
     */
    @GetMapping("/EditRegistration")
    public String edit(HttpSession session, Model model) {
        RegistrationForm form = new RegistrationForm();
        User user = (User) session.getAttribute(Constants.USER_KEY);
        if (user != null) {
            populateForm(form, user);
            form.setTask(Constants.EDIT);
            model.addAttribute("user", user);
        } else {
            form.setTask(Constants.CREATE);
        }
        model.addAttribute("registrationForm", form);
        model.addAttribute("token", TokenSupport.saveToken(session));
        return "Registration";
    }

    /**
     * Insert or update a User object. If no user is logged in a new user is
     * created and automatically logged in, otherwise the existing user is
     * updated.
     */
    @PostMapping("/SaveRegistration")
    public String save(@ModelAttribute("registrationForm") RegistrationForm form,
                       BindingResult result,
                       @RequestParam(value = "_cancel", required = false) String cancel,
                       @RequestParam(value = "token", required = false) String token,
                       HttpSession session,
                       Model model) throws Exception {

        if (cancel != null) {
            TokenSupport.resetToken(session);
            session.removeAttribute(Constants.SUBSCRIPTION_KEY);
            return "redirect:/MainMenu";
        }

        User user = (User) session.getAttribute(Constants.USER_KEY);
        boolean updating = (user != null);
        form.setTask(updating ? Constants.EDIT : Constants.CREATE);

        // Field-level validation (mirrors the Struts validator pass).
        validator.validate(form, result);
        if (result.hasErrors()) {
            return redisplay(form, user, session, model);
        }

        // Transactional token check (duplicate-submit protection).
        if (!TokenSupport.isTokenValid(session, token)) {
            result.reject(Constants.MSG_TRANSACTION_TOKEN);
            return redisplay(form, user, session, model);
        }
        TokenSupport.resetToken(session);

        if (!updating) {
            // Additional validations performed when creating a new user.
            if (userDatabase.findUser(form.getUsername()) != null) {
                result.rejectValue("username", "error.username.unique",
                        new Object[] {form.getUsername()}, "That username is already in use");
            }
            if (!StringUtils.hasLength(form.getPassword())) {
                result.rejectValue("password", "error.password.required", "Password is required");
                if (!StringUtils.hasLength(form.getPassword2())) {
                    result.rejectValue("password2", "error.password2.required",
                            "Confirmation password is required");
                }
            }
            if (result.hasErrors()) {
                return redisplay(form, user, session, model);
            }
            user = userDatabase.createUser(form.getUsername());
            session.setAttribute(Constants.USER_KEY, user);
        }

        populateUser(user, form);
        userDatabase.save();

        return "redirect:/MainMenu";
    }

    private String redisplay(RegistrationForm form, User user,
                             HttpSession session, Model model) {
        if (user != null) {
            model.addAttribute("user", user);
        }
        model.addAttribute("token", TokenSupport.saveToken(session));
        return "Registration";
    }

    /** Populate the form from an existing user (for editing). */
    private void populateForm(RegistrationForm form, User user) {
        form.setUsername(user.getUsername());
        form.setFullName(user.getFullName());
        form.setFromAddress(user.getFromAddress());
        form.setReplyToAddress(user.getReplyToAddress());
        form.setPassword(null);
        form.setPassword2(null);
    }

    /** Populate the user from the submitted form, preserving the password if blank. */
    private void populateUser(User user, RegistrationForm form) {
        user.setFullName(form.getFullName());
        user.setFromAddress(form.getFromAddress());
        user.setReplyToAddress(form.getReplyToAddress());
        if (StringUtils.hasLength(form.getPassword())) {
            user.setPassword(form.getPassword());
        }
    }

}
