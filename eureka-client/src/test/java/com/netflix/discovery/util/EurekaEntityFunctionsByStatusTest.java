/*
 * Copyright 2019 Netflix, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with License.
 * You may obtain a copy of License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See License for the specific language governing permissions
 * limitations under License.
 */

package com.netflix.discovery.util;

import com.netflix.appinfo.InstanceInfo;
import com.netflix.appinfo.InstanceInfo.InstanceStatus;
import com.netflix.discovery.shared.Application;
import com.netflix.discovery.shared.Applications;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

public class EurekaEntityFunctionsByStatusTest {

    private Application createAppWithStatus(
            String appId, String instanceId,
            InstanceStatus status) {
        InstanceInfo instanceInfo = Mockito.mock(InstanceInfo.class);
        Mockito.when(instanceInfo.getId()).thenReturn(instanceId);
        Mockito.when(instanceInfo.getAppName()).thenReturn(appId);
        Mockito.when(instanceInfo.getStatus()).thenReturn(status);
        Mockito.when(instanceInfo.getActionType())
                .thenReturn(InstanceInfo.ActionType.ADDED);
        Application application = new Application(appId);
        application.addInstance(instanceInfo);
        return application;
    }

    private Applications createApplications(Application... applications) {
        return new Applications("appsHashCode",
                1559658285l, new ArrayList<>(Arrays.asList(applications)));
    }

    /**
     * SMOKE: existing countInstances behaviour, unchanged by this ticket.
     * Must pass now.
     */
    @Test
    public void testCountInstancesIfApplicationsHasInstancesReturnSize() {
        Application application = createAppWithStatus("foo", "foo",
                InstanceStatus.UP);
        Applications applications = createApplications(application);
        Assert.assertEquals(1,
                EurekaEntityFunctions.countInstances(applications));
    }

    /**
     * New behaviour: countInstancesByStatus returns correct per-status counts
     * when applications contain instances with mixed statuses.
     */
    @Test
    public void testCountInstancesByStatusWithMixedStatusesReturnsCorrectCounts() {
        Application app1 = createAppWithStatus("app1", "i1", InstanceStatus.UP);
        Application app2 = createAppWithStatus("app2", "i2", InstanceStatus.UP);
        Application app3 = createAppWithStatus("app3", "i3", InstanceStatus.DOWN);
        Application app4 = createAppWithStatus("app4", "i4",
                InstanceStatus.OUT_OF_SERVICE);

        Applications applications = createApplications(app1, app2, app3, app4);

        Map<InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(applications);

        Assert.assertEquals(2, (int) result.get(InstanceStatus.UP));
        Assert.assertEquals(1, (int) result.get(InstanceStatus.DOWN));
        Assert.assertEquals(1, (int) result.get(InstanceStatus.OUT_OF_SERVICE));
        Assert.assertEquals(0, (int) result.get(InstanceStatus.STARTING));
        Assert.assertEquals(0, (int) result.get(InstanceStatus.UNKNOWN));
    }

    /**
     * New behaviour: every InstanceStatus key is present in the result map
     * even when no instance has that status.
     */
    @Test
    public void testCountInstancesByStatusAllStatusKeysPresent() {
        Application application = createAppWithStatus("app1", "i1",
                InstanceStatus.UP);
        Applications applications = createApplications(application);

        Map<InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(applications);

        for (InstanceStatus status : InstanceStatus.values()) {
            Assert.assertTrue(
                    "Missing key for status: " + status,
                    result.containsKey(status));
        }
    }

    /**
     * New behaviour: null applications returns a map with all statuses set to 0
     * and does not throw.
     */
    @Test
    public void testCountInstancesByStatusWithNullApplicationsReturnsAllZeros() {
        Map<InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(null);

        Assert.assertNotNull(result);
        for (InstanceStatus status : InstanceStatus.values()) {
            Assert.assertTrue(
                    "Missing key for status: " + status,
                    result.containsKey(status));
            Assert.assertEquals(
                    "Expected 0 for status: " + status,
                    0, (int) result.get(status));
        }
    }

    /**
     * New behaviour: empty Applications (no registered apps) returns a map
     * with all statuses set to 0.
     */
    @Test
    public void testCountInstancesByStatusWithEmptyApplicationsReturnsAllZeros() {
        Applications applications = new Applications();

        Map<InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(applications);

        Assert.assertNotNull(result);
        for (InstanceStatus status : InstanceStatus.values()) {
            Assert.assertTrue(
                    "Missing key for status: " + status,
                    result.containsKey(status));
            Assert.assertEquals(
                    "Expected 0 for status: " + status,
                    0, (int) result.get(status));
        }
    }

    /**
     * New behaviour: single UP instance across multiple apps where only one
     * app has instances — counts correctly.
     */
    @Test
    public void testCountInstancesByStatusSingleUpInstanceReturnsSingleUp() {
        Application appWithInstance = createAppWithStatus("app1", "i1",
                InstanceStatus.UP);
        Application emptyApp = new Application("app2");
        Applications applications = createApplications(appWithInstance, emptyApp);

        Map<InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(applications);

        Assert.assertEquals(1, (int) result.get(InstanceStatus.UP));
        Assert.assertEquals(0, (int) result.get(InstanceStatus.DOWN));
        Assert.assertEquals(0, (int) result.get(InstanceStatus.STARTING));
        Assert.assertEquals(0, (int) result.get(InstanceStatus.OUT_OF_SERVICE));
        Assert.assertEquals(0, (int) result.get(InstanceStatus.UNKNOWN));
    }
}
