/*
 * Copyright 2012 Netflix, Inc.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package com.netflix.eureka.resources;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.xml.bind.annotation.XmlRootElement;

import com.netflix.eureka.EurekaServerContext;
import com.netflix.eureka.EurekaServerContextHolder;
import com.netflix.eureka.Version;

/**
 * A JAX-RS resource for exposing the Eureka protocol version information.
 *
 * @author Change Management Agent
 */
@Path("/{version}/version")
@Produces({"application/xml", "application/json"})
public class VersionResource {

    @Inject
    VersionResource(EurekaServerContext server) {
        // Constructor for dependency injection
    }

    public VersionResource() {
        this(EurekaServerContextHolder.getInstance().getServerContext());
    }

    /**
     * Returns the current Eureka protocol version.
     *
     * @return VersionInfo object containing the version string
     */
    @GET
    public VersionInfo getVersion() {
        return new VersionInfo(Version.V2.name());
    }

    /**
     * A simple DTO class that holds version information.
     */
    @XmlRootElement
    public static class VersionInfo {
        private String version;

        // Default constructor for JAXB
        public VersionInfo() {
        }

        public VersionInfo(String version) {
            this.version = version;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }
    }
}
