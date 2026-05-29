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

import java.util.List;

import jakarta.servlet.http.HttpSession;
import org.apache.struts.apps.mailreader.dao.Subscription;
import org.apache.struts.apps.mailreader.dao.User;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.apache.struts.apps.mailreader.web.form.SubscriptionForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Provides subscription editing, deleting and saving, replacing the Struts
 * SubscriptionAction.
 */
@Controller
public class SubscriptionController {

    private static final List<String> SERVER_TYPES = List.of("imap", "pop3");

    private final UserDatabase userDatabase;

    public SubscriptionController(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
    }

    @GetMapping("/EditSubscription")
    public String edit(@RequestParam(value = "host", required = false)
                       String host,
                       HttpSession session,
                       Model model) {
        return prepare(host, "Edit", session, model);
    }

    @GetMapping("/DeleteSubscription")
    public String delete(@RequestParam(value = "host", required = false)
                         String host,
                         HttpSession session,
                         Model model) {
        return prepare(host, "Delete", session, model);
    }

    private String prepare(String host, String task, HttpSession session,
                           Model model) {
        User user = (User) session.getAttribute(SessionKeys.USER);
        if (user == null) {
            return "redirect:/Logon";
        }

        SubscriptionForm form = new SubscriptionForm();
        String trimmedHost = trimToNull(host);
        if (trimmedHost != null) {
            Subscription subscription = user.findSubscription(trimmedHost);
            if (subscription == null) {
                return "redirect:/Error";
            }
            session.setAttribute(SessionKeys.SUBSCRIPTION, subscription);
            form.setHost(subscription.getHost());
            form.setUsername(subscription.getUsername());
            form.setPassword(subscription.getPassword());
            form.setType(subscription.getType());
            form.setAutoConnect(subscription.getAutoConnect());
            form.setTask(task);
        } else {
            session.removeAttribute(SessionKeys.SUBSCRIPTION);
            form.setTask("Create");
        }

        addCommonAttributes(model, user, form);
        return "Subscription";
    }

    @PostMapping("/SaveSubscription")
    public String save(@ModelAttribute("subscriptionForm") SubscriptionForm form,
                       BindingResult errors,
                       @RequestParam(value = "_cancel", required = false)
                       String cancel,
                       HttpSession session,
                       Model model) {

        User user = (User) session.getAttribute(SessionKeys.USER);
        if (user == null) {
            return "redirect:/Logon";
        }

        if (cancel != null) {
            session.removeAttribute(SessionKeys.SUBSCRIPTION);
            return "redirect:/EditRegistration";
        }

        Subscription subscription =
                (Subscription) session.getAttribute(SessionKeys.SUBSCRIPTION);

        if ("Delete".equals(form.getTask())) {
            if (subscription != null) {
                user.removeSubscription(subscription);
                session.removeAttribute(SessionKeys.SUBSCRIPTION);
                saveDatabase();
            }
            return "redirect:/EditRegistration";
        }

        validate(form, errors);
        if (errors.hasErrors()) {
            addCommonAttributes(model, user, form);
            return "Subscription";
        }

        if (subscription == null) {
            subscription = user.createSubscription(trimToNull(form.getHost()));
            session.setAttribute(SessionKeys.SUBSCRIPTION, subscription);
        }

        subscription.setUsername(trimToNull(form.getUsername()));
        subscription.setPassword(trimToNull(form.getPassword()));
        subscription.setType(form.getType());
        subscription.setAutoConnect(form.isAutoConnect());

        saveDatabase();
        session.removeAttribute(SessionKeys.SUBSCRIPTION);
        return "redirect:/EditRegistration";
    }

    private void validate(SubscriptionForm form, BindingResult errors) {
        if (isBlank(form.getHost())) {
            errors.rejectValue("host", "error.host.required");
        }
        if (isBlank(form.getUsername())) {
            errors.rejectValue("username", "error.username.required");
        }
        if (isBlank(form.getPassword())) {
            errors.rejectValue("password", "error.password.required");
        }
    }

    private void addCommonAttributes(Model model, User user,
                                     SubscriptionForm form) {
        model.addAttribute("subscriptionForm", form);
        model.addAttribute("user", user);
        model.addAttribute("serverTypes", SERVER_TYPES);
    }

    private void saveDatabase() {
        try {
            userDatabase.save();
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error when saving user", e);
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
