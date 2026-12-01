/*
 * Copyright 2019 Netflix, Inc.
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

package com.netflix.discovery.util;

import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.shared.Application;
import com.netflix.discovery.shared.Applications;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Map;

public class EurekaEntityFunctionsCountByStatusTest {

    private Application createSingleInstanceAppWithStatus(
            String appId, String instanceId,
            InstanceInfo.InstanceStatus status) {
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

    /** SMOKE: existing countInstances behaviour, unchanged by the ticket. Must pass now. */
    @Test
    public void testCountInstancesSmokeTest() {
        InstanceInfo instanceInfo = Mockito.mock(InstanceInfo.class);
        Mockito.when(instanceInfo.getId()).thenReturn("foo");
        Mockito.when(instanceInfo.getAppName()).thenReturn("foo");
        Mockito.when(instanceInfo.getStatus())
                .thenReturn(InstanceInfo.InstanceStatus.UP);
        Mockito.when(instanceInfo.getActionType())
                .thenReturn(InstanceInfo.ActionType.ADDED);
        Application application = new Application("foo");
        application.addInstance(instanceInfo);
        Applications applications = createApplications(application);

        Assert.assertEquals(1, EurekaEntityFunctions.countInstances(applications));
    }

    /** New behaviour: null input returns all-zero map, no exception. */
    @Test
    public void testCountInstancesByStatusWhenNullApplicationsReturnsAllZeros() {
        Map<InstanceInfo.InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(null);

        for (InstanceInfo.InstanceStatus status :
                InstanceInfo.InstanceStatus.values()) {
            Assert.assertTrue(
                    "Expected key " + status + " in result",
                    result.containsKey(status));
            Assert.assertEquals(
                    "Expected 0 count for status " + status,
                    Integer.valueOf(0), result.get(status));
        }
    }

    /** New behaviour: empty Applications returns all-zero map. */
    @Test
    public void testCountInstancesByStatusWhenEmptyApplicationsReturnsAllZeros() {
        Applications emptyApplications = createApplications();

        Map<InstanceInfo.InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(emptyApplications);

        for (InstanceInfo.InstanceStatus status :
                InstanceInfo.InstanceStatus.values()) {
            Assert.assertTrue(
                    "Expected key " + status + " in result",
                    result.containsKey(status));
            Assert.assertEquals(
                    "Expected 0 count for status " + status,
                    Integer.valueOf(0), result.get(status));
        }
    }

    /** New behaviour: result key set equals every InstanceStatus value. */
    @Test
    public void testCountInstancesByStatusResultContainsAllStatusValues() {
        Application application = createSingleInstanceAppWithStatus(
                "foo", "foo1", InstanceInfo.InstanceStatus.UP);
        Applications applications = createApplications(application);

        Map<InstanceInfo.InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(applications);

        Assert.assertEquals(
                "Result must have one entry per InstanceStatus value",
                InstanceInfo.InstanceStatus.values().length, result.size());
        Assert.assertEquals(
                "Result key set must equal all InstanceStatus values",
                EnumSet.allOf(InstanceInfo.InstanceStatus.class),
                result.keySet());
    }

    /** New behaviour: mixed statuses produce correct per-status counts. */
    @Test
    public void testCountInstancesByStatusWithMixedStatusesReturnsCorrectCounts() {
        Application appUp1 = createSingleInstanceAppWithStatus(
                "svcA", "a1", InstanceInfo.InstanceStatus.UP);
        Application appUp2 = createSingleInstanceAppWithStatus(
                "svcB", "b1", InstanceInfo.InstanceStatus.UP);
        Application appDown = createSingleInstanceAppWithStatus(
                "svcC", "c1", InstanceInfo.InstanceStatus.DOWN);
        Application appStarting = createSingleInstanceAppWithStatus(
                "svcD", "d1", InstanceInfo.InstanceStatus.STARTING);
        Applications applications = createApplications(
                appUp1, appUp2, appDown, appStarting);

        Map<InstanceInfo.InstanceStatus, Integer> result =
                EurekaEntityFunctions.countInstancesByStatus(applications);

        Assert.assertEquals("UP count should be 2",
                Integer.valueOf(2), result.get(InstanceInfo.InstanceStatus.UP));
        Assert.assertEquals("DOWN count should be 1",
                Integer.valueOf(1), result.get(InstanceInfo.InstanceStatus.DOWN));
        Assert.assertEquals("STARTING count should be 1",
                Integer.valueOf(1),
                result.get(InstanceInfo.InstanceStatus.STARTING));
        Assert.assertEquals("OUT_OF_SERVICE count should be 0",
                Integer.valueOf(0),
                result.get(InstanceInfo.InstanceStatus.OUT_OF_SERVICE));
        Assert.assertEquals("UNKNOWN count should be 0",
                Integer.valueOf(0),
                result.get(InstanceInfo.InstanceStatus.UNKNOWN));
    }

    /** New behaviour: calling countInstancesByStatus does not change countInstances result. */
    @Test
    public void testCountInstancesByStatusDoesNotAffectCountInstances() {
        Application application = createSingleInstanceAppWithStatus(
                "foo", "foo", InstanceInfo.InstanceStatus.UP);
        Applications applications = createApplications(application);

        EurekaEntityFunctions.countInstancesByStatus(applications);

        Assert.assertEquals("countInstances must be unaffected",
                1, EurekaEntityFunctions.countInstances(applications));
    }
}
