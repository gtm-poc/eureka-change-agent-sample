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
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Response;

import com.netflix.eureka.EurekaServerContext;
import com.netflix.eureka.EurekaServerContextHolder;
import com.netflix.eureka.Version;

/**
 * A <em>jersey</em> resource that handles requests to the version endpoint.
 * Returns the protocol version being used.
 *
 * @author Change Management Agent
 */
@Path("/{version}/version")
@Produces({"application/xml", "application/json"})
public class VersionResource {

    private final EurekaServerContext serverContext;

    @Inject
    public VersionResource(EurekaServerContext serverContext) {
        this.serverContext = serverContext;
    }

    public VersionResource() {
        this(EurekaServerContextHolder.getInstance().getServerContext());
    }

    /**
     * Gets the protocol version.
     *
     * @param version the version path parameter (e.g., "v1", "v2", "V1", "V2")
     * @return a response containing the version information
     */
    @GET
    public Response getVersion(@PathParam("version") String version) {
        CurrentRequestVersion.set(Version.toEnum(version));
        try {
            Version versionEnum = Version.toEnum(version);
            VersionResponse response = new VersionResponse(versionEnum.name());
            return Response.ok(response).build();
        } finally {
            CurrentRequestVersion.remove();
        }
    }
}
