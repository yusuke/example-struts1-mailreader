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
package org.apache.struts.apps.mailreader.config;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.apache.struts.apps.mailreader.dao.impl.memory.MemoryUserDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

/**
 * Initializes the in-memory {@link UserDatabase} that was previously bootstrapped
 * by the Struts {@code MemoryDatabasePlugIn}.
 *
 * <p>The seed data file is read from the classpath and copied to a writable
 * temporary file so that the database can persist subsequent changes, mirroring
 * the behaviour of the original plug-in.</p>
 */
@Configuration
public class DatabaseConfig {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);

    @Bean(destroyMethod = "close")
    public UserDatabase userDatabase(
            @Value("classpath:database.xml") Resource seed) throws Exception {

        MemoryUserDatabase database = new MemoryUserDatabase();

        // Copy the seed resource to a writable temp file so save() works.
        Path target = Files.createTempFile("mailreader-database", ".xml");
        try (InputStream is = seed.getInputStream()) {
            Files.copy(is, target, StandardCopyOption.REPLACE_EXISTING);
        }
        log.info("Initializing in-memory user database from '{}'", target);

        database.setPathname(target.toString());
        database.open();
        return database;
    }

}
