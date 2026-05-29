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

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Changes the user's {@link Locale}, replacing the Struts LocaleAction.
 */
@Controller
public class LocaleController {

    private final LocaleResolver localeResolver;

    public LocaleController(LocaleResolver localeResolver) {
        this.localeResolver = localeResolver;
    }

    @GetMapping("/Locale")
    public String changeLocale(
            @RequestParam(value = "language", required = false) String language,
            @RequestParam(value = "country", required = false) String country,
            @RequestParam(value = "page", required = false) String page,
            HttpServletRequest request,
            HttpServletResponse response) {

        Locale locale = RequestContextUtils.getLocale(request);
        if (isNotBlank(language) && isNotBlank(country)) {
            locale = new Locale(language, country);
        } else if (isNotBlank(language)) {
            locale = new Locale(language, "");
        }
        localeResolver.setLocale(request, response, locale);

        if (isNotBlank(page)) {
            return "redirect:" + page;
        }
        return "redirect:/Welcome";
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

}
