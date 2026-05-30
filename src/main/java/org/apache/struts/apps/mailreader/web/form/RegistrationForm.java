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
package org.apache.struts.apps.mailreader.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.apache.struts.apps.mailreader.Constants;

/**
 * Backing form for the registration page, replacing the Struts
 * {@code RegistrationForm} DynaValidatorForm.
 *
 * <p>Password matching and uniqueness for newly created users are enforced in
 * the controller, mirroring the additional validations the original
 * {@code RegistrationAction} performed on a "Create".</p>
 */
public class RegistrationForm {

    @NotBlank(message = "{error.username.required}")
    private String username;

    private String password;

    private String password2;

    @NotBlank(message = "{error.fullName.required}")
    private String fullName;

    @NotBlank(message = "{error.fromAddress.required}")
    @Email(message = "{error.fromAddress.format}")
    private String fromAddress;

    @Email(message = "{error.replyToAddress.format}")
    private String replyToAddress;

    /** Current task: "Create" or "Edit". */
    private String task = Constants.CREATE;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword2() {
        return password2;
    }

    public void setPassword2(String password2) {
        this.password2 = password2;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFromAddress() {
        return fromAddress;
    }

    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }

    public String getReplyToAddress() {
        return replyToAddress;
    }

    public void setReplyToAddress(String replyToAddress) {
        this.replyToAddress = replyToAddress;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

}
