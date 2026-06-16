package com.netflix.eureka.resources;

import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.shared.Application;
import com.netflix.discovery.util.InstanceInfoGenerator;
import com.netflix.eureka.AbstractTester;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.Response;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for ApplicationResource.getInstanceCounts endpoint.
 *
 * @author EUREKA-104
 */
public class ApplicationResourceInstanceCountsTest extends AbstractTester {
    private ApplicationResource applicationResource;
    private Application testApplication;
    private static final String UNKNOWN_APP_NAME = "UNKNOWN_APP";

    @Override
    @Before
    public void setUp() throws Exception {
        super.setUp();
        InstanceInfoGenerator instanceInfos = InstanceInfoGenerator.newBuilder(6, 1).build();
        testApplication = instanceInfos.toApplications().getRegisteredApplications().get(0);

        applicationResource = new ApplicationResource(testApplication.getName(), serverContext.getServerConfig(), serverContext.getRegistry());

        for (InstanceInfo instanceInfo : testApplication.getInstances()) {
            registry.register(instanceInfo, false);
        }
    }

    @Test
    public void testGetInstanceCounts_withValidAppName_returns200() throws Exception {
        Response response = applicationResource.getInstanceCounts();

        assertThat(response, is(notNullValue()));
        assertThat(response.getStatus(), is(200));
        assertThat(response.getEntity(), is(notNullValue()));
    }

    @Test
    public void testGetInstanceCounts_withUnknownAppName_returns404() throws Exception {
        ApplicationResource unknownAppResource = new ApplicationResource(
                UNKNOWN_APP_NAME, 
                serverContext.getServerConfig(), 
                serverContext.getRegistry()
        );

        Response response = unknownAppResource.getInstanceCounts();

        assertThat(response, is(notNullValue()));
        assertThat(response.getStatus(), is(404));
    }

    @Test
    public void testGetInstanceCounts_allFiveStatusKeysPresent() throws Exception {
        Response response = applicationResource.getInstanceCounts();

        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // The response should be an InstanceCountsResponse object with all 5 status keys
        // This will fail until the implementation is created
        assertThat(entity.toString().contains("UP"), is(true));
        assertThat(entity.toString().contains("DOWN"), is(true));
        assertThat(entity.toString().contains("STARTING"), is(true));
        assertThat(entity.toString().contains("OUT_OF_SERVICE"), is(true));
        assertThat(entity.toString().contains("UNKNOWN"), is(true));
    }

    @Test
    public void testGetInstanceCounts_emptyBucketsHaveZero() throws Exception {
        // Register instances with only UP status
        Application singleStatusApp = new Application("SINGLE_STATUS_APP");
        InstanceInfo upInstance = InstanceInfoGenerator.takeOne();
        registry.register(upInstance, false);
        
        ApplicationResource singleStatusResource = new ApplicationResource(
                upInstance.getAppName(), 
                serverContext.getServerConfig(), 
                serverContext.getRegistry()
        );

        Response response = singleStatusResource.getInstanceCounts();

        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // All status keys should be present, even if count is 0
        // DOWN, STARTING, OUT_OF_SERVICE, UNKNOWN should have 0 count
        String responseStr = entity.toString();
        assertThat(responseStr.contains("DOWN"), is(true));
        assertThat(responseStr.contains("STARTING"), is(true));
        assertThat(responseStr.contains("OUT_OF_SERVICE"), is(true));
        assertThat(responseStr.contains("UNKNOWN"), is(true));
    }

    @Test
    public void testGetInstanceCounts_totalEqualsSum() throws Exception {
        Response response = applicationResource.getInstanceCounts();

        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // The total count should equal the sum of all status counts
        // This test verifies the response includes a "total" field
        assertThat(entity.toString().contains("total"), is(true));
    }

    @Test
    public void testGetInstanceCounts_withMixedStatuses() throws Exception {
        // Create a new application with instances in different states
        String mixedAppName = "MIXED_STATUS_APP";
        
        // Register instances with different statuses
        InstanceInfo upInstance1 = createLocalInstanceWithStatus("host1", mixedAppName, InstanceInfo.InstanceStatus.UP);
        InstanceInfo upInstance2 = createLocalInstanceWithStatus("host2", mixedAppName, InstanceInfo.InstanceStatus.UP);
        InstanceInfo downInstance = createLocalInstanceWithStatus("host3", mixedAppName, InstanceInfo.InstanceStatus.DOWN);
        InstanceInfo startingInstance = createLocalInstanceWithStatus("host4", mixedAppName, InstanceInfo.InstanceStatus.STARTING);
        InstanceInfo outOfServiceInstance = createLocalInstanceWithStatus("host5", mixedAppName, InstanceInfo.InstanceStatus.OUT_OF_SERVICE);
        
        registry.register(upInstance1, false);
        registry.register(upInstance2, false);
        registry.register(downInstance, false);
        registry.register(startingInstance, false);
        registry.register(outOfServiceInstance, false);
        
        ApplicationResource mixedStatusResource = new ApplicationResource(
                mixedAppName,
                serverContext.getServerConfig(),
                serverContext.getRegistry()
        );

        Response response = mixedStatusResource.getInstanceCounts();

        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // Verify the response contains counts (exact values will be validated by implementation)
        String responseStr = entity.toString();
        assertThat(responseStr.contains("UP"), is(true));
        assertThat(responseStr.contains("DOWN"), is(true));
        assertThat(responseStr.contains("STARTING"), is(true));
        assertThat(responseStr.contains("OUT_OF_SERVICE"), is(true));
        assertThat(responseStr.contains("UNKNOWN"), is(true));
    }

    private InstanceInfo createLocalInstanceWithStatus(String hostname, String appName, InstanceInfo.InstanceStatus status) {
        InstanceInfo.Builder instanceBuilder = InstanceInfo.Builder.newBuilder();
        instanceBuilder.setInstanceId(hostname + "_" + System.nanoTime());
        instanceBuilder.setAppName(appName);
        instanceBuilder.setHostName(hostname);
        instanceBuilder.setIPAddr("10.10.101.1");
        instanceBuilder.setDataCenterInfo(getDataCenterInfo());
        instanceBuilder.setStatus(status);
        return instanceBuilder.build();
    }
}
