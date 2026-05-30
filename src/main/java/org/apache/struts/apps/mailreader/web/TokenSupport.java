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

import java.util.UUID;

import org.apache.struts.apps.mailreader.Constants;

import jakarta.servlet.http.HttpSession;

/**
 * Minimal transactional-token support, replacing the Struts {@code saveToken}
 * / {@code isTokenValid} / {@code resetToken} mechanism used to detect
 * duplicate form submissions.
 */
public final class TokenSupport {

    private TokenSupport() {
    }

    /** Generate a new token, store it in the session and return it. */
    public static String saveToken(HttpSession session) {
        String token = UUID.randomUUID().toString();
        session.setAttribute(Constants.TOKEN_KEY, token);
        return token;
    }

    /** Return the token currently stored in the session, or {@code null}. */
    public static String currentToken(HttpSession session) {
        Object token = session.getAttribute(Constants.TOKEN_KEY);
        return token == null ? null : token.toString();
    }

    /** Return true if the submitted token matches the one held in session. */
    public static boolean isTokenValid(HttpSession session, String submitted) {
        Object saved = session.getAttribute(Constants.TOKEN_KEY);
        return saved != null && saved.equals(submitted);
    }

    /** Clear any token stored in the session. */
    public static void resetToken(HttpSession session) {
        session.removeAttribute(Constants.TOKEN_KEY);
    }

}
