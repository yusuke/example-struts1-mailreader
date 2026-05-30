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

import java.util.Locale;

import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Changes the user's {@link Locale}, replacing the Struts {@code LocaleAction}.
 * After updating the locale, control is redirected to the {@code page} request
 * parameter when present, otherwise to the Welcome page.
 */
@Controller
public class LocaleController {

    private final LocaleResolver localeResolver;

    public LocaleController(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @GetMapping("/Locale")
    public String locale(
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String page,
            HttpServletRequest request,
            HttpServletResponse response) {

        Locale locale = localeResolver.resolveLocale(request);
        if (StringUtils.hasText(language) && StringUtils.hasText(country)) {
            locale = new Locale(language, country);
        } else if (StringUtils.hasText(language)) {
            locale = new Locale(language);
        }
        localeResolver.setLocale(request, response, locale);

        if (StringUtils.hasText(page)) {
            return "redirect:" + page;
        }
        return "redirect:/Welcome";
    }

}
