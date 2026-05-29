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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

/**
 * Loads the in-memory {@link UserDatabase} used by the application.
 *
 * <p>The seed data ({@code database.xml}) is bundled on the classpath. Because
 * {@link MemoryUserDatabase} reads from and writes to a file system path, the
 * seed file is copied into a writable temporary location before the database
 * is opened.</p>
 */
@Configuration
public class DatabaseConfig {

    @Bean(destroyMethod = "close")
    public UserDatabase userDatabase(
            ResourceLoader resourceLoader,
            @Value("${mailreader.database.location:classpath:database.xml}")
            String databaseLocation) throws Exception {

        Path workingFile = Files.createTempFile("mailreader-database", ".xml");
        try (InputStream in =
                     resourceLoader.getResource(databaseLocation).getInputStream()) {
            Files.copy(in, workingFile, StandardCopyOption.REPLACE_EXISTING);
        }

        MemoryUserDatabase database = new MemoryUserDatabase();
        database.setPathname(workingFile.toAbsolutePath().toString());
        database.open();
        return database;
    }

}
