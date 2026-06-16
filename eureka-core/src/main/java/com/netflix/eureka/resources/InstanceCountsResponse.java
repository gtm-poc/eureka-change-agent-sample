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

import com.netflix.appinfo.InstanceInfo;

import java.util.Map;

/**
 * Response DTO for instance counts grouped by InstanceStatus.
 *
 * @author EUREKA-104
 */
public class InstanceCountsResponse {
    private final int up;
    private final int down;
    private final int starting;
    private final int outOfService;
    private final int unknown;
    private final int total;

    public InstanceCountsResponse(Map<InstanceInfo.InstanceStatus, Integer> counts) {
        this.up = counts.getOrDefault(InstanceInfo.InstanceStatus.UP, 0);
        this.down = counts.getOrDefault(InstanceInfo.InstanceStatus.DOWN, 0);
        this.starting = counts.getOrDefault(InstanceInfo.InstanceStatus.STARTING, 0);
        this.outOfService = counts.getOrDefault(InstanceInfo.InstanceStatus.OUT_OF_SERVICE, 0);
        this.unknown = counts.getOrDefault(InstanceInfo.InstanceStatus.UNKNOWN, 0);
        this.total = this.up + this.down + this.starting + this.outOfService + this.unknown;
    }

    public int getUp() {
        return up;
    }

    public int getDown() {
        return down;
    }

    public int getStarting() {
        return starting;
    }

    public int getOutOfService() {
        return outOfService;
    }

    public int getUnknown() {
        return unknown;
    }

    public int getTotal() {
        return total;
    }
}
