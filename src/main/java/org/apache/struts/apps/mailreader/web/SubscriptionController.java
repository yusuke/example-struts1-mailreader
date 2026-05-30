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

import org.apache.struts.apps.mailreader.Constants;
import org.apache.struts.apps.mailreader.dao.Subscription;
import org.apache.struts.apps.mailreader.dao.User;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.apache.struts.apps.mailreader.web.form.SubscriptionForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.SmartValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

/**
 * Provides Edit, Delete and Save methods for a user's mail subscriptions,
 * replacing the Struts {@code SubscriptionAction}.
 */
@Controller
public class SubscriptionController {

    private final UserDatabase userDatabase;
    private final SmartValidator validator;

    public SubscriptionController(UserDatabase userDatabase, SmartValidator validator) {
        this.userDatabase = userDatabase;
        this.validator = validator;
    }

    @ModelAttribute("serverTypes")
    public List<ServerType> serverTypes() {
        return List.of(
                new ServerType("IMAP Protocol", "imap"),
                new ServerType("POP3 Protocol", "pop3"));
    }

    /**
     * Retrieve the Subscription object to edit, or present a blank form for a
     * new subscription. The user must be logged in.
     */
    @GetMapping("/EditSubscription")
    public String edit(@RequestParam(required = false) String host,
                       HttpSession session, Model model) {

        User user = (User) session.getAttribute(Constants.USER_KEY);
        if (user == null) {
            return "redirect:/Logon";
        }

        SubscriptionForm form = new SubscriptionForm();
        if (host != null) {
            Subscription subscription = user.findSubscription(host);
            if (subscription == null) {
                return "Error";
            }
            session.setAttribute(Constants.SUBSCRIPTION_KEY, subscription);
            populateForm(form, subscription);
            form.setTask(Constants.EDIT);
        }
        model.addAttribute("user", user);
        model.addAttribute("subscriptionForm", form);
        return "Subscription";
    }

    /**
     * Prepare for a Delete operation by populating the form and setting the
     * task to Delete (the page then asks for confirmation).
     */
    @GetMapping("/DeleteSubscription")
    public String delete(@RequestParam String host, HttpSession session, Model model) {
        String result = edit(host, session, model);
        if ("Subscription".equals(result)) {
            SubscriptionForm form = (SubscriptionForm) model.getAttribute("subscriptionForm");
            if (form != null) {
                form.setTask(Constants.DELETE);
            }
        }
        return result;
    }

    /**
     * Insert, update or delete a Subscription object.
     */
    @PostMapping("/SaveSubscription")
    public String save(@ModelAttribute("subscriptionForm") SubscriptionForm form,
                       BindingResult result,
                       @RequestParam(value = "_cancel", required = false) String cancel,
                       HttpSession session, Model model) throws Exception {

        User user = (User) session.getAttribute(Constants.USER_KEY);
        if (user == null) {
            return "redirect:/Logon";
        }

        if (cancel != null) {
            session.removeAttribute(Constants.SUBSCRIPTION_KEY);
            return "redirect:/EditRegistration";
        }

        Subscription subscription =
                (Subscription) session.getAttribute(Constants.SUBSCRIPTION_KEY);

        if (Constants.DELETE.equals(form.getTask())) {
            if (subscription != null) {
                user.removeSubscription(subscription);
                session.removeAttribute(Constants.SUBSCRIPTION_KEY);
                userDatabase.save();
            }
            return "redirect:/EditRegistration";
        }

        // Field-level validation for create/edit (mirrors the Struts validator).
        validator.validate(form, result);
        if (result.hasErrors()) {
            model.addAttribute("user", user);
            return "Subscription";
        }

        if (subscription == null) {
            subscription = user.createSubscription(form.getHost());
            session.setAttribute(Constants.SUBSCRIPTION_KEY, subscription);
        }

        populateSubscription(subscription, form);
        userDatabase.save();
        session.removeAttribute(Constants.SUBSCRIPTION_KEY);

        return "redirect:/EditRegistration";
    }

    private void populateForm(SubscriptionForm form, Subscription subscription) {
        form.setHost(subscription.getHost());
        form.setUsername(subscription.getUsername());
        form.setPassword(subscription.getPassword());
        form.setType(subscription.getType());
        form.setAutoConnect(subscription.getAutoConnect());
    }

    private void populateSubscription(Subscription subscription, SubscriptionForm form) {
        subscription.setUsername(form.getUsername());
        subscription.setPassword(form.getPassword());
        subscription.setType(form.getType());
        subscription.setAutoConnect(form.isAutoConnect());
    }

}
