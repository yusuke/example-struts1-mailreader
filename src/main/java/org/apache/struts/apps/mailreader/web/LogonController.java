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
import org.apache.struts.apps.mailreader.dao.ExpiredPasswordException;
import org.apache.struts.apps.mailreader.dao.User;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.apache.struts.apps.mailreader.web.form.LogonForm;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * Validates a user logon and logs users off, replacing the Struts
 * {@code LogonAction} and {@code LogoffAction}.
 */
@Controller
public class LogonController {

    private static final Logger log = LoggerFactory.getLogger(LogonController.class);

    private final UserDatabase userDatabase;

    public LogonController(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
    }

    @ModelAttribute("logonForm")
    public LogonForm logonForm() {
        return new LogonForm();
    }

    /** Display the logon page (was the Struts {@code /Logon.do} wildcard). */
    @GetMapping("/Logon")
    public String logon() {
        return "Logon";
    }

    @PostMapping("/SubmitLogon")
    public String submit(@Valid @ModelAttribute("logonForm") LogonForm form,
                         BindingResult result,
                         HttpSession session) throws ExpiredPasswordException {

        if (result.hasErrors()) {
            return "Logon";
        }

        String username = form.getUsername();

        // Mimic the demo's expired-password account.
        if ("Hermes".equals(username)) {
            throw new ExpiredPasswordException("Hermes");
        }

        User user = userDatabase.findUser(username);
        if (user == null || !user.getPassword().equals(form.getPassword())) {
            result.reject("error.password.mismatch");
            return "Logon";
        }

        session.setAttribute(Constants.USER_KEY, user);
        if (log.isDebugEnabled()) {
            log.debug("User '{}' logged on in session {}",
                    user.getUsername(), session.getId());
        }
        return "redirect:/MainMenu";
    }

    /** Show the "password has expired" page. */
    @GetMapping("/ChangePassword")
    public String changePassword() {
        return "ChangePassword";
    }

    /** Process a user logoff by invalidating the session. */
    @GetMapping("/Logoff")
    public String logoff(HttpSession session) {
        User user = (User) session.getAttribute(Constants.USER_KEY);
        if (user != null && log.isDebugEnabled()) {
            log.debug("User '{}' logged off in session {}",
                    user.getUsername(), session.getId());
        }
        session.removeAttribute(Constants.SUBSCRIPTION_KEY);
        session.removeAttribute(Constants.USER_KEY);
        session.invalidate();
        return "redirect:/Welcome";
    }

}
