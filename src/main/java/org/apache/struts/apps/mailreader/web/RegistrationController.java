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

import java.util.regex.Pattern;

import jakarta.servlet.http.HttpSession;
import org.apache.struts.apps.mailreader.dao.ExpiredPasswordException;
import org.apache.struts.apps.mailreader.dao.User;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.apache.struts.apps.mailreader.web.form.RegistrationForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Provides registration editing and saving, replacing the Struts
 * RegistrationAction.
 */
@Controller
public class RegistrationController {

    private static final Pattern EMAIL =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserDatabase userDatabase;

    public RegistrationController(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
    }

    @GetMapping("/EditRegistration")
    public String edit(HttpSession session, Model model) {
        RegistrationForm form = new RegistrationForm();
        User user = (User) session.getAttribute(SessionKeys.USER);
        if (user != null) {
            form.setUsername(user.getUsername());
            form.setFullName(user.getFullName());
            form.setFromAddress(user.getFromAddress());
            form.setReplyToAddress(user.getReplyToAddress());
            form.setTask("Edit");
            model.addAttribute("user", user);
        } else {
            form.setTask("Create");
        }
        model.addAttribute("registrationForm", form);
        return "Registration";
    }

    @PostMapping("/SaveRegistration")
    public String save(@ModelAttribute("registrationForm") RegistrationForm form,
                       BindingResult errors,
                       @RequestParam(value = "_cancel", required = false)
                       String cancel,
                       HttpSession session,
                       Model model) {

        if (cancel != null) {
            session.removeAttribute(SessionKeys.SUBSCRIPTION);
            return "redirect:/MainMenu";
        }

        User user = (User) session.getAttribute(SessionKeys.USER);
        boolean creating = (user == null);
        form.setTask(creating ? "Create" : "Edit");

        validateCommon(form, errors);

        if (creating) {
            validateCreate(form, errors);
        }

        if (errors.hasErrors()) {
            if (!creating) {
                model.addAttribute("user", user);
            }
            return "Registration";
        }

        if (creating) {
            user = userDatabase.createUser(trimToNull(form.getUsername()));
            session.setAttribute(SessionKeys.USER, user);
        }

        populate(user, form);
        try {
            userDatabase.save();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unexpected error when saving user "
                            + user.getUsername(), e);
        }

        return "redirect:/MainMenu";
    }

    private void validateCommon(RegistrationForm form, BindingResult errors) {
        if (isBlank(form.getUsername())) {
            errors.rejectValue("username", "error.username.required");
        }
        if (isBlank(form.getFullName())) {
            errors.rejectValue("fullName", "error.fullName.required");
        }
        if (isBlank(form.getFromAddress())) {
            errors.rejectValue("fromAddress", "error.fromAddress.required");
        } else if (!EMAIL.matcher(form.getFromAddress().trim()).matches()) {
            errors.rejectValue("fromAddress", "error.fromAddress.format");
        }
        if (!isBlank(form.getReplyToAddress())
                && !EMAIL.matcher(form.getReplyToAddress().trim()).matches()) {
            errors.rejectValue("replyToAddress", "error.replyToAddress.format");
        }
    }

    private void validateCreate(RegistrationForm form, BindingResult errors) {
        String username = trimToNull(form.getUsername());
        if (username != null) {
            try {
                if (userDatabase.findUser(username) != null) {
                    errors.rejectValue("username", "error.username.unique",
                            new Object[]{username}, null);
                }
            } catch (ExpiredPasswordException e) {
                errors.rejectValue("username", "error.username.unique",
                        new Object[]{username}, null);
            }
        }
        if (isBlank(form.getPassword())) {
            errors.rejectValue("password", "error.password.required");
        }
        if (isBlank(form.getPassword2())) {
            errors.rejectValue("password2", "error.password2.required");
        }
        if (!isBlank(form.getPassword()) && !isBlank(form.getPassword2())
                && !form.getPassword().equals(form.getPassword2())) {
            errors.rejectValue("password2", "error.password.match");
        }
    }

    private void populate(User user, RegistrationForm form) {
        user.setFullName(trimToNull(form.getFullName()));
        user.setFromAddress(trimToNull(form.getFromAddress()));
        user.setReplyToAddress(trimToNull(form.getReplyToAddress()));
        String password = trimToNull(form.getPassword());
        if (password != null) {
            user.setPassword(password);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

}
