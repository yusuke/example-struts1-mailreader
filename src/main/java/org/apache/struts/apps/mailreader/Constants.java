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
package org.apache.struts.apps.mailreader;

/**
 * Manifest constants for the MailReader application.
 */
public final class Constants {

    private Constants() {
    }

    // --- Task tokens ----

    /** The token representing a "create" task. */
    public static final String CREATE = "Create";

    /** The token representing a "delete" task. */
    public static final String DELETE = "Delete";

    /** The token representing an "edit" task. */
    public static final String EDIT = "Edit";

    /** The token representing a "save" task. */
    public static final String SAVE = "Save";

    // --- Session / request attribute keys ----

    /**
     * The session scope attribute under which the User object
     * for the currently logged in user is stored.
     */
    public static final String USER_KEY = "user";

    /**
     * The session scope attribute under which the Subscription object
     * currently selected by our logged-in User is stored.
     */
    public static final String SUBSCRIPTION_KEY = "subscription";

    /**
     * The request attribute key under which the WelcomeController stores
     * a list of error messages, if required resources are missing.
     */
    public static final String ERROR_KEY = "ERROR";

    /**
     * The session attribute key for the transactional control token used to
     * detect duplicate form submissions.
     */
    public static final String TOKEN_KEY = "org.apache.struts.apps.mailreader.TOKEN";

    // ---- Error tokens ----

    /** The resource key for an error with the transactional token. */
    public static final String MSG_TRANSACTION_TOKEN = "error.transaction.token";

    /** A static message in case the user database is not loaded. */
    public static final String ERROR_DATABASE_NOT_LOADED =
            "ERROR:  User database not loaded -- check application logs for error messages.";

    /** A static message in case message resources are not loaded. */
    public static final String ERROR_MESSAGES_NOT_LOADED =
            "ERROR:  Message resources not loaded -- check application logs for error messages.";

}
