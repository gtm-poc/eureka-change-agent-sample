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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.shared.Application;
import com.netflix.discovery.util.InstanceInfoGenerator;
import com.netflix.eureka.AbstractTester;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.Response;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.when;

/**
 * Test class for the instance-counts endpoint in ApplicationResource.
 * 
 * @author Change Management Agent
 */
public class ApplicationResourceInstanceCountsTest extends AbstractTester {
    private ApplicationResource applicationResource;
    private Application testApplication;
    private ObjectMapper objectMapper;

    @Override
    @Before
    public void setUp() throws Exception {
        super.setUp();
        objectMapper = new ObjectMapper();
    }

    @Test
    public void testInstanceCounts_withMixedStatuses_returnsCorrectCounts() throws Exception {
        // Setup application with instances in different statuses
        InstanceInfoGenerator instanceInfos = InstanceInfoGenerator.newBuilder(5, 1).build();
        testApplication = instanceInfos.toApplications().getRegisteredApplications().get(0);
        
        // Modify instance statuses to have a mix
        InstanceInfo instance1 = testApplication.getInstances().get(0);
        InstanceInfo instance2 = testApplication.getInstances().get(1);
        InstanceInfo instance3 = testApplication.getInstances().get(2);
        InstanceInfo instance4 = testApplication.getInstances().get(3);
        InstanceInfo instance5 = testApplication.getInstances().get(4);
        
        // Create new instances with specific statuses
        InstanceInfo upInstance1 = new InstanceInfo.Builder(instance1).setStatus(InstanceInfo.InstanceStatus.UP).build();
        InstanceInfo upInstance2 = new InstanceInfo.Builder(instance2).setStatus(InstanceInfo.InstanceStatus.UP).build();
        InstanceInfo downInstance = new InstanceInfo.Builder(instance3).setStatus(InstanceInfo.InstanceStatus.DOWN).build();
        InstanceInfo startingInstance = new InstanceInfo.Builder(instance4).setStatus(InstanceInfo.InstanceStatus.STARTING).build();
        InstanceInfo outOfServiceInstance = new InstanceInfo.Builder(instance5).setStatus(InstanceInfo.InstanceStatus.OUT_OF_SERVICE).build();
        
        // Register instances
        registry.register(upInstance1, false);
        registry.register(upInstance2, false);
        registry.register(downInstance, false);
        registry.register(startingInstance, false);
        registry.register(outOfServiceInstance, false);
        
        // Mock registry to return our test application
        when(registry.getApplication(testApplication.getName())).thenReturn(testApplication);
        
        applicationResource = new ApplicationResource(testApplication.getName(), serverContext.getServerConfig(), serverContext.getRegistry());

        // Execute
        Response response = applicationResource.getInstanceCounts();

        // Verify
        assertThat(response.getStatus(), is(200));
        assertThat(response.getEntity(), notNullValue());
        
        String jsonResponse = String.valueOf(response.getEntity());
        JsonNode jsonNode = objectMapper.readTree(jsonResponse);
        
        // Verify counts for each status
        assertThat(jsonNode.has("UP"), is(true));
        assertThat(jsonNode.get("UP").asInt(), is(2));
        
        assertThat(jsonNode.has("DOWN"), is(true));
        assertThat(jsonNode.get("DOWN").asInt(), is(1));
        
        assertThat(jsonNode.has("STARTING"), is(true));
        assertThat(jsonNode.get("STARTING").asInt(), is(1));
        
        assertThat(jsonNode.has("OUT_OF_SERVICE"), is(true));
        assertThat(jsonNode.get("OUT_OF_SERVICE").asInt(), is(1));
        
        assertThat(jsonNode.has("UNKNOWN"), is(true));
        assertThat(jsonNode.get("UNKNOWN").asInt(), is(0));
        
        // Verify total
        assertThat(jsonNode.has("total"), is(true));
        assertThat(jsonNode.get("total").asInt(), is(5));
    }

    @Test
    public void testInstanceCounts_unknownAppName_returns404() throws Exception {
        // Setup
        String unknownAppName = "UNKNOWN_APP";
        when(registry.getApplication(unknownAppName)).thenReturn(null);
        
        applicationResource = new ApplicationResource(unknownAppName, serverContext.getServerConfig(), serverContext.getRegistry());

        // Execute
        Response response = applicationResource.getInstanceCounts();

        // Verify
        assertThat(response.getStatus(), is(404));
    }

    @Test
    public void testInstanceCounts_allStatusKeysPresent_evenWhenZero() throws Exception {
        // Setup application with instances all having UP status
        InstanceInfoGenerator instanceInfos = InstanceInfoGenerator.newBuilder(3, 1).build();
        testApplication = instanceInfos.toApplications().getRegisteredApplications().get(0);
        
        // Set all instances to UP status
        for (InstanceInfo instance : testApplication.getInstances()) {
            InstanceInfo upInstance = new InstanceInfo.Builder(instance).setStatus(InstanceInfo.InstanceStatus.UP).build();
            registry.register(upInstance, false);
        }
        
        when(registry.getApplication(testApplication.getName())).thenReturn(testApplication);
        
        applicationResource = new ApplicationResource(testApplication.getName(), serverContext.getServerConfig(), serverContext.getRegistry());

        // Execute
        Response response = applicationResource.getInstanceCounts();

        // Verify
        assertThat(response.getStatus(), is(200));
        
        String jsonResponse = String.valueOf(response.getEntity());
        JsonNode jsonNode = objectMapper.readTree(jsonResponse);
        
        // Verify all 5 status keys are present
        assertThat(jsonNode.has("UP"), is(true));
        assertThat(jsonNode.has("DOWN"), is(true));
        assertThat(jsonNode.has("STARTING"), is(true));
        assertThat(jsonNode.has("OUT_OF_SERVICE"), is(true));
        assertThat(jsonNode.has("UNKNOWN"), is(true));
        
        // Verify counts - only UP should be non-zero
        assertThat(jsonNode.get("UP").asInt(), is(3));
        assertThat(jsonNode.get("DOWN").asInt(), is(0));
        assertThat(jsonNode.get("STARTING").asInt(), is(0));
        assertThat(jsonNode.get("OUT_OF_SERVICE").asInt(), is(0));
        assertThat(jsonNode.get("UNKNOWN").asInt(), is(0));
        
        assertThat(jsonNode.has("total"), is(true));
        assertThat(jsonNode.get("total").asInt(), is(3));
    }

    @Test
    public void testInstanceCounts_emptyApplication_returnsZeroCounts() throws Exception {
        // Setup application with no instances
        testApplication = new Application("EMPTY_APP");
        
        when(registry.getApplication(testApplication.getName())).thenReturn(testApplication);
        
        applicationResource = new ApplicationResource(testApplication.getName(), serverContext.getServerConfig(), serverContext.getRegistry());

        // Execute
        Response response = applicationResource.getInstanceCounts();

        // Verify
        assertThat(response.getStatus(), is(200));
        
        String jsonResponse = String.valueOf(response.getEntity());
        JsonNode jsonNode = objectMapper.readTree(jsonResponse);
        
        // Verify all status keys present with 0
        assertThat(jsonNode.get("UP").asInt(), is(0));
        assertThat(jsonNode.get("DOWN").asInt(), is(0));
        assertThat(jsonNode.get("STARTING").asInt(), is(0));
        assertThat(jsonNode.get("OUT_OF_SERVICE").asInt(), is(0));
        assertThat(jsonNode.get("UNKNOWN").asInt(), is(0));
        
        assertThat(jsonNode.get("total").asInt(), is(0));
    }
}
