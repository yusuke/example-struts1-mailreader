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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

/**
 * Forwards to the logon page when no user is logged in, otherwise renders the
 * main menu. Replaces the Struts {@code MainMenuAction}.
 */
@Controller
public class MainMenuController {

    @GetMapping("/MainMenu")
    public String mainMenu(HttpSession session, Model model) {
        User user = (User) session.getAttribute(Constants.USER_KEY);
        if (user == null) {
            return "redirect:/Logon";
        }
        model.addAttribute("user", user);
        return "MainMenu";
    }

}
