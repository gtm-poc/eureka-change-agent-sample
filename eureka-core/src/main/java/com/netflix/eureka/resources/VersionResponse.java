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

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A simple POJO representing the version response for the version endpoint.
 *
 * @author Change Management Agent
 */
public class VersionResponse {

    @JsonProperty("version")
    private String version;

    /**
     * No-arg constructor for Jersey/Jackson serialization.
     */
    public VersionResponse() {
    }

    /**
     * Constructor with version parameter.
     *
     * @param version the protocol version (e.g., "V1", "V2")
     */
    public VersionResponse(String version) {
        this.version = version;
    }

    /**
     * Gets the version.
     *
     * @return the version string
     */
    public String getVersion() {
        return version;
    }

    /**
     * Sets the version.
     *
     * @param version the version string
     */
    public void setVersion(String version) {
        this.version = version;
    }
}
