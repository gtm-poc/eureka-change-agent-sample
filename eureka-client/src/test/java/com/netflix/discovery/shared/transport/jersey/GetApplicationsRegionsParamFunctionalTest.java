/*
 * Copyright 2015 Netflix, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.netflix.discovery.shared.transport.jersey;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import com.netflix.discovery.shared.Applications;
import com.netflix.discovery.shared.resolver.DefaultEndpoint;
import com.netflix.discovery.shared.transport.EurekaHttpClient;
import com.netflix.discovery.shared.transport.EurekaHttpRequest;
import com.netflix.discovery.shared.transport.EurekaHttpResponse;
import com.netflix.discovery.shared.transport.EurekaTransportEventListener;
import com.netflix.discovery.shared.transport.SimpleEurekaHttpServer;
import com.netflix.discovery.shared.transport.TransportClientFactory;
import com.netflix.discovery.util.InstanceInfoGenerator;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static com.netflix.discovery.shared.transport.EurekaHttpResponse.anEurekaHttpResponse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Functional tests that verify the outgoing HTTP request to 'apps/' carries
 * the correct 'regions' query parameter when {@link AbstractJerseyEurekaHttpClient#getApplications}
 * is called with various combinations of valid, null and blank region names.
 *
 * BUG-301 fix scenarios:
 *   FS-1: null region is filtered out; only valid regions appear in the parameter.
 *   FS-2: when only null/blank regions are supplied the parameter is omitted entirely.
 *   FS-3: all-valid region names are passed through unchanged (regression guard).
 */
public class GetApplicationsRegionsParamFunctionalTest {

    /* ------------------------------------------------------------------ */
    /* Infrastructure                                                       */
    /* ------------------------------------------------------------------ */

    /** Collects every request the Jersey client sends to the embedded server. */
    private final List<EurekaHttpRequest> capturedRequests = new ArrayList<EurekaHttpRequest>();

    private final EurekaTransportEventListener eventListener = new EurekaTransportEventListener() {
        @Override
        public void onHttpRequest(EurekaHttpRequest request) {
            capturedRequests.add(request);
        }
    };

    /** Mock Eureka server that the Jersey 1.x client actually talks to. */
    private SimpleEurekaHttpServer httpServer;

    /** The request handler backing the server – returns a canned Applications response. */
    private EurekaHttpClient requestHandler;

    /** The subject under test. */
    private EurekaHttpClient jerseyClient;

    @Before
    public void setUp() throws Exception {
        capturedRequests.clear();

        requestHandler = mock(EurekaHttpClient.class);
        httpServer = new SimpleEurekaHttpServer(requestHandler, eventListener);

        // Prepare a canned "getApplications" response so the client does not fail mid-flight.
        Applications apps = InstanceInfoGenerator.newBuilder(1, 1).build().toApplications();
        EurekaHttpResponse<Applications> ok = anEurekaHttpResponse(200, apps)
                .headers("Content-Type", "application/json")
                .build();

        // The server parses the 'regions' parameter and delegates to the right mock method.
        // We cover all combinations the tests will exercise.
        when(requestHandler.getApplications()).thenReturn(ok);
        when(requestHandler.getApplications("us-east-1")).thenReturn(ok);
        when(requestHandler.getApplications("eu-west-1")).thenReturn(ok);
        when(requestHandler.getApplications("us-east-1,eu-west-1")).thenReturn(ok);

        TransportClientFactory factory = JerseyEurekaHttpClientFactory.newBuilder()
                .withClientName("regionsParamFunctionalTestClient")
                .build();
        jerseyClient = factory.newClient(new DefaultEndpoint(httpServer.getServiceURI().toString()));
    }

    @After
    public void tearDown() throws Exception {
        if (jerseyClient != null) {
            jerseyClient.shutdown();
        }
        if (httpServer != null) {
            httpServer.shutdown();
        }
    }

    /* ------------------------------------------------------------------ */
    /* SMOKE: existing behaviour – two valid regions, comma-separated       */
    /* ------------------------------------------------------------------ */

    /**
     * SMOKE (FS-3): getApplications("us-east-1", "eu-west-1") must produce
     * regions=us-east-1,eu-west-1 in the outgoing request URI.
     */
    @Test
    public void fs3_allValidRegions_areCommaSeparatedInQueryParam() throws Exception {
        jerseyClient.getApplications("us-east-1", "eu-west-1");

        URI requestURI = lastAppsGetURI();
        String regionsParam = queryParam(requestURI, "regions");

        assertEquals(
                "FS-3: regions parameter must contain both valid regions",
                "us-east-1,eu-west-1",
                regionsParam
        );
    }

    /* ------------------------------------------------------------------ */
    /* FS-1: null region entry is filtered; surviving region remains        */
    /* ------------------------------------------------------------------ */

    /**
     * FS-1: getApplications("us-east-1", null) must produce regions=us-east-1
     * — the literal text "null" must NOT appear in the query string.
     */
    @Test
    public void fs1_nullRegionEntry_isFilteredOut_leavingValidRegion() throws Exception {
        jerseyClient.getApplications("us-east-1", (String) null);

        URI requestURI = lastAppsGetURI();
        String regionsParam = queryParam(requestURI, "regions");

        assertEquals(
                "FS-1: null region must be filtered; only the valid region must remain",
                "us-east-1",
                regionsParam
        );
    }

    /* ------------------------------------------------------------------ */
    /* FS-2: when no usable region remains, 'regions' param must be absent */
    /* ------------------------------------------------------------------ */

    /**
     * FS-2a: getApplications((String) null) — single null vararg — must
     * send NO 'regions' query parameter.
     */
    @Test
    public void fs2a_singleNullRegion_producesNoRegionsQueryParam() throws Exception {
        jerseyClient.getApplications((String) null);

        URI requestURI = lastAppsGetURI();
        String regionsParam = queryParam(requestURI, "regions");

        assertNull(
                "FS-2a: no usable region → 'regions' query parameter must be absent",
                regionsParam
        );
    }

    /**
     * FS-2b: getApplications(null, "") — null + blank varargs — must
     * send NO 'regions' query parameter.
     */
    @Test
    public void fs2b_nullAndBlankRegions_produceNoRegionsQueryParam() throws Exception {
        jerseyClient.getApplications(null, "");

        URI requestURI = lastAppsGetURI();
        String regionsParam = queryParam(requestURI, "regions");

        assertNull(
                "FS-2b: all regions null/blank → 'regions' query parameter must be absent",
                regionsParam
        );
    }

    /* ------------------------------------------------------------------ */
    /* Helpers                                                              */
    /* ------------------------------------------------------------------ */

    /** Returns the URI of the last captured GET request to the 'apps/' path. */
    private URI lastAppsGetURI() {
        for (int i = capturedRequests.size() - 1; i >= 0; i--) {
            EurekaHttpRequest req = capturedRequests.get(i);
            if ("GET".equals(req.getRequestMethod())
                    && req.getRequestURI().getPath().matches("/v2/apps[/]?")) {
                return req.getRequestURI();
            }
        }
        throw new AssertionError("No GET apps/ request was captured. Captured: " + capturedRequests);
    }

    /**
     * Parses a single-valued query parameter from a URI.
     * Returns {@code null} if the parameter is absent.
     */
    private static String queryParam(URI uri, String name) {
        String query = uri.getQuery();
        if (query == null || query.isEmpty()) {
            return null;
        }
        for (String part : query.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2 && name.equals(kv[0])) {
                return kv[1];
            }
        }
        return null;
    }
}
