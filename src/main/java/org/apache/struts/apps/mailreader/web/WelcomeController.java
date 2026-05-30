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

import java.util.ArrayList;
import java.util.List;

import org.apache.struts.apps.mailreader.Constants;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Confirms required resources are available before displaying the initial page,
 * replacing the Struts {@code WelcomeAction}. Also handles the index redirect
 * and the "walking tour" link.
 */
@Controller
public class WelcomeController {

    private final UserDatabase userDatabase;

    public WelcomeController(UserDatabase userDatabase) {
        this.userDatabase = userDatabase;
    }

    /** Redirect default requests to the Welcome action (was index.jsp). */
    @GetMapping("/")
    public String index() {
        return "redirect:/Welcome";
    }

    @GetMapping("/Welcome")
    public String welcome(Model model) {
        List<String> messages = new ArrayList<>();

        if (userDatabase == null) {
            messages.add(Constants.ERROR_DATABASE_NOT_LOADED);
        }

        if (!messages.isEmpty()) {
            model.addAttribute(Constants.ERROR_KEY, messages);
            return "Error";
        }

        return "Welcome";
    }

    /** Display the "walking tour" documentation (static resource). */
    @GetMapping("/Tour")
    public String tour() {
        return "redirect:/tour.html";
    }

}
