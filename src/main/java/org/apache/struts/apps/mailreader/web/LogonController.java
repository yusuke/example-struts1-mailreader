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

import jakarta.servlet.http.HttpSession;
import org.apache.struts.apps.mailreader.dao.ExpiredPasswordException;
import org.apache.struts.apps.mailreader.dao.User;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.apache.struts.apps.mailreader.web.form.LogonForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Handles logon, logoff and the main menu, replacing the Struts LogonAction,
 * LogoffAction and MainMenuAction.
 */
@Controller
public class LogonController {

    private static final int PASSWORD_MIN = 3;
    private static final int PASSWORD_MAX = 16;

    private final UserDatabase userDatabase;

    public LogonController(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
    }

    @ModelAttribute("logonForm")
    public LogonForm logonForm() {
        return new LogonForm();
    }

    @GetMapping("/Logon")
    public String logon() {
        return "Logon";
    }

    @PostMapping("/SubmitLogon")
    public String submitLogon(@ModelAttribute("logonForm") LogonForm form,
                              BindingResult errors,
                              HttpSession session) {

        String username = trimToNull(form.getUsername());
        String password = trimToNull(form.getPassword());

        validate(form, errors);
        if (errors.hasErrors()) {
            return "Logon";
        }

        try {
            User user = lookupUser(username, password, errors);
            if (errors.hasErrors() || user == null) {
                return "Logon";
            }
            session.setAttribute(SessionKeys.USER, user);
            return "redirect:/MainMenu";
        } catch (ExpiredPasswordException e) {
            return "redirect:/ChangePassword";
        }
    }

    @GetMapping("/MainMenu")
    public String mainMenu(HttpSession session, Model model) {
        User user = (User) session.getAttribute(SessionKeys.USER);
        if (user == null) {
            return "redirect:/Logon";
        }
        model.addAttribute("user", user);
        return "MainMenu";
    }

    @GetMapping("/Logoff")
    public String logoff(HttpSession session) {
        session.removeAttribute(SessionKeys.SUBSCRIPTION);
        session.removeAttribute(SessionKeys.USER);
        session.invalidate();
        return "redirect:/Welcome";
    }

    @GetMapping("/ChangePassword")
    public String changePassword() {
        return "ChangePassword";
    }

    private void validate(LogonForm form, BindingResult errors) {
        if (isBlank(form.getUsername())) {
            errors.rejectValue("username", "error.username.required");
        }
        String password = form.getPassword();
        if (isBlank(password)) {
            errors.rejectValue("password", "error.password.required");
        } else {
            String trimmed = password.trim();
            if (trimmed.length() < PASSWORD_MIN) {
                errors.rejectValue("password", "error.password.minlength",
                        new Object[]{PASSWORD_MIN}, null);
            }
            if (trimmed.length() > PASSWORD_MAX) {
                errors.rejectValue("password", "error.password.maxlength",
                        new Object[]{PASSWORD_MAX}, null);
            }
        }
    }

    private User lookupUser(String username, String password,
                            BindingResult errors)
            throws ExpiredPasswordException {

        if (userDatabase == null) {
            errors.reject("error.database.missing");
            return null;
        }
        if ("Hermes".equals(username)) {
            throw new ExpiredPasswordException("Hermes");
        }
        User user = userDatabase.findUser(username);
        if (user != null && !user.getPassword().equals(password)) {
            user = null;
        }
        if (user == null) {
            errors.reject("error.password.mismatch");
        }
        return user;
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
