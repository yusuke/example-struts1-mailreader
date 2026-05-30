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
package org.apache.struts.apps.mailreader.dao.impl.memory;


import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.struts.apps.mailreader.dao.Subscription;
import org.apache.struts.apps.mailreader.dao.User;
import org.apache.struts.apps.mailreader.dao.UserDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;


/**
 * <p>Concrete implementation of {@link UserDatabase} for an in-memory
 * database backed by an XML data file.</p>
 *
 * <p>The original Struts implementation loaded the data file with Apache
 * Commons Digester. This Spring Boot migration replaces Digester with the
 * JDK's built-in DOM parser so that no legacy Struts/Commons dependencies are
 * required.</p>
 */
public class MemoryUserDatabase implements UserDatabase {


    /**
     * Logging output for this user database instance.
     */
    private final Logger log = LoggerFactory.getLogger(this.getClass());


    /**
     * The {@link User}s associated with this UserDatabase, keyed by username.
     */
    private final Map<String, User> users = new HashMap<>();

    private boolean open = false;


    // ------------------------------------------------------------- Properties


    /**
     * Absolute pathname to the persistent file we use for loading and storing
     * persistent data.
     */
    private String pathname = null;

    private String pathnameOld = null;

    private String pathnameNew = null;

    public String getPathname() {
        return (this.pathname);
    }

    public void setPathname(String pathname) {
        this.pathname = pathname;
        pathnameOld = pathname + ".old";
        pathnameNew = pathname + ".new";
    }


    // --------------------------------------------------------- Public Methods


    // See interface for Javadoc
    public void close() throws Exception {

        save();
        this.open = false;

    }


    // See interface for Javadoc
    public User createUser(String username) {

        synchronized (users) {
            if (users.get(username) != null) {
                throw new IllegalArgumentException("Duplicate user '" +
                                                   username + "'");
            }
            if (log.isTraceEnabled()) {
                log.trace("Creating user '{}'", username);
            }
            MemoryUser user = new MemoryUser(this, username);
            users.put(username, user);
            return (user);
        }

    }


    // See interface for Javadoc
    public User findUser(String username) {

        synchronized (users) {
            return users.get(username);
        }

    }


    // See interface for Javadoc
    public User[] findUsers() {

        synchronized (users) {
            return users.values().toArray(new User[0]);
        }

    }


    /**
     * <p>Load the database contents from the configured {@link #pathname}.</p>
     */
    public void open() throws Exception {

        if (log.isDebugEnabled()) {
            log.debug("Loading database from '{}'", pathname);
        }

        try (InputStream is = new FileInputStream(pathname)) {
            load(is);
            this.open = true;
        } catch (Exception e) {
            log.error("Loading database from '{}'", pathname, e);
            throw e;
        }

    }


    /**
     * <p>Populate this database by parsing the supplied XML input stream.</p>
     *
     * @param is the XML stream describing the database contents
     * @throws Exception if the stream cannot be parsed
     */
    public void load(InputStream is) throws Exception {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(is);

        Element root = document.getDocumentElement();
        NodeList userNodes = root.getElementsByTagName("user");
        for (int i = 0; i < userNodes.getLength(); i++) {
            Element userElement = (Element) userNodes.item(i);
            User user = createUser(userElement.getAttribute("username"));
            user.setFromAddress(attr(userElement, "fromAddress"));
            user.setFullName(attr(userElement, "fullName"));
            user.setPassword(attr(userElement, "password"));
            user.setReplyToAddress(attr(userElement, "replyToAddress"));

            NodeList subNodes = userElement.getElementsByTagName("subscription");
            for (int j = 0; j < subNodes.getLength(); j++) {
                Element subElement = (Element) subNodes.item(j);
                Subscription subscription =
                        user.createSubscription(subElement.getAttribute("host"));
                String autoConnect = subElement.getAttribute("autoConnect");
                subscription.setAutoConnect(
                        "true".equalsIgnoreCase(autoConnect)
                                || "yes".equalsIgnoreCase(autoConnect));
                subscription.setPassword(attr(subElement, "password"));
                subscription.setType(attr(subElement, "type"));
                subscription.setUsername(attr(subElement, "username"));
            }
        }

    }

    /**
     * Return the named attribute value, or {@code null} if it was not present.
     */
    private static String attr(Element element, String name) {
        return element.hasAttribute(name) ? element.getAttribute(name) : null;
    }


    // See interface for Javadoc
    public void removeUser(User user) {

        if (!(this == user.getDatabase())) {
            throw new IllegalArgumentException
                ("User not associated with this database");
        }
        if (log.isTraceEnabled()) {
            log.trace("Removing user '{}'", user.getUsername());
        }
        synchronized (users) {
            users.remove(user.getUsername());
        }

    }


    // See interface for Javadoc
    public void save() throws Exception {

        if (pathname == null) {
            // No persistent backing file configured; data lives in memory only.
            return;
        }

        if (log.isDebugEnabled()) {
            log.debug("Saving database to '{}'", pathname);
        }
        File fileNew = new File(pathnameNew);

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fileNew),
                        StandardCharsets.UTF_8))) {

            // Print the file prolog
            writer.println("<?xml version='1.0'?>");
            writer.println("<database>");

            // Print entries for each defined user and associated subscriptions
            for (User user : findUsers()) {
                writer.print("  ");
                writer.println(user);
                for (Subscription subscription : user.getSubscriptions()) {
                    writer.print("    ");
                    writer.println(subscription);
                    writer.print("    ");
                    writer.println("</subscription>");
                }
                writer.print("  ");
                writer.println("</user>");
            }

            // Print the file epilog
            writer.println("</database>");

            // Check for errors that occurred while printing
            if (writer.checkError()) {
                throw new IOException("Saving database to '" + pathname + "'");
            }
        } catch (IOException e) {
            fileNew.delete();
            throw e;
        }


        // Perform the required renames to permanently save this file
        File fileOrig = new File(pathname);
        File fileOld = new File(pathnameOld);
        if (fileOrig.exists()) {
            fileOld.delete();
            if (!fileOrig.renameTo(fileOld)) {
                throw new IOException
                    ("Renaming '" + pathname + "' to '" + pathnameOld + "'");
            }
        }
        if (!fileNew.renameTo(fileOrig)) {
            if (fileOld.exists()) {
                fileOld.renameTo(fileOrig);
            }
            throw new IOException
                ("Renaming '" + pathnameNew + "' to '" + pathname + "'");
        }
        fileOld.delete();

    }

    public boolean isOpen() {
        return this.open;
    }

}
