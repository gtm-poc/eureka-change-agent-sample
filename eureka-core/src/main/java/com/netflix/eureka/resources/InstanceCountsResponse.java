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
 * Response object for instance counts endpoint.
 * Contains counts of instances grouped by status.
 *
 * @author Change Management Agent
 */
public class InstanceCountsResponse {

    @JsonProperty("UP")
    private int up;

    @JsonProperty("DOWN")
    private int down;

    @JsonProperty("STARTING")
    private int starting;

    @JsonProperty("OUT_OF_SERVICE")
    private int outOfService;

    @JsonProperty("UNKNOWN")
    private int unknown;

    @JsonProperty("total")
    private int total;

    public InstanceCountsResponse() {
        // Default constructor for Jackson
    }

    public InstanceCountsResponse(int up, int down, int starting, int outOfService, int unknown, int total) {
        this.up = up;
        this.down = down;
        this.starting = starting;
        this.outOfService = outOfService;
        this.unknown = unknown;
        this.total = total;
    }

    public int getUp() {
        return up;
    }

    public void setUp(int up) {
        this.up = up;
    }

    public int getDown() {
        return down;
    }

    public void setDown(int down) {
        this.down = down;
    }

    public int getStarting() {
        return starting;
    }

    public void setStarting(int starting) {
        this.starting = starting;
    }

    public int getOutOfService() {
        return outOfService;
    }

    public void setOutOfService(int outOfService) {
        this.outOfService = outOfService;
    }

    public int getUnknown() {
        return unknown;
    }

    public void setUnknown(int unknown) {
        this.unknown = unknown;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
