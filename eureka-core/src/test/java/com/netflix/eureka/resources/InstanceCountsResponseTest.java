package com.netflix.eureka.resources;

import com.netflix.appinfo.InstanceInfo;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for InstanceCountsResponse DTO.
 *
 * @author EUREKA-104
 */
public class InstanceCountsResponseTest {

    @Test
    public void testInstanceCountsResponse_construction() {
        Map<InstanceInfo.InstanceStatus, Integer> counts = new HashMap<>();
        counts.put(InstanceInfo.InstanceStatus.UP, 5);
        counts.put(InstanceInfo.InstanceStatus.DOWN, 2);
        counts.put(InstanceInfo.InstanceStatus.STARTING, 1);
        counts.put(InstanceInfo.InstanceStatus.OUT_OF_SERVICE, 0);
        counts.put(InstanceInfo.InstanceStatus.UNKNOWN, 0);

        InstanceCountsResponse response = new InstanceCountsResponse(counts);

        assertThat(response, is(notNullValue()));
    }

    @Test
    public void testInstanceCountsResponse_allStatusKeysPresent() {
        Map<InstanceInfo.InstanceStatus, Integer> counts = new HashMap<>();
        counts.put(InstanceInfo.InstanceStatus.UP, 5);

        InstanceCountsResponse response = new InstanceCountsResponse(counts);

        // The response should contain all five status keys
        assertThat(response.getUp(), is(notNullValue()));
        assertThat(response.getDown(), is(notNullValue()));
        assertThat(response.getStarting(), is(notNullValue()));
        assertThat(response.getOutOfService(), is(notNullValue()));
        assertThat(response.getUnknown(), is(notNullValue()));
    }

    @Test
    public void testInstanceCountsResponse_emptyBucketsAreZero() {
        Map<InstanceInfo.InstanceStatus, Integer> counts = new HashMap<>();
        counts.put(InstanceInfo.InstanceStatus.UP, 3);

        InstanceCountsResponse response = new InstanceCountsResponse(counts);

        // All status keys should have 0 for missing statuses
        assertThat(response.getUp(), is(3));
        assertThat(response.getDown(), is(0));
        assertThat(response.getStarting(), is(0));
        assertThat(response.getOutOfService(), is(0));
        assertThat(response.getUnknown(), is(0));
    }

    @Test
    public void testInstanceCountsResponse_totalEqualsSum() {
        Map<InstanceInfo.InstanceStatus, Integer> counts = new HashMap<>();
        counts.put(InstanceInfo.InstanceStatus.UP, 5);
        counts.put(InstanceInfo.InstanceStatus.DOWN, 2);
        counts.put(InstanceInfo.InstanceStatus.STARTING, 1);
        counts.put(InstanceInfo.InstanceStatus.OUT_OF_SERVICE, 3);
        counts.put(InstanceInfo.InstanceStatus.UNKNOWN, 1);

        InstanceCountsResponse response = new InstanceCountsResponse(counts);

        // Total should be 5 + 2 + 1 + 3 + 1 = 12
        assertThat(response.getTotal(), is(12));
    }

    @Test
    public void testInstanceCountsResponse_withAllZeros() {
        Map<InstanceInfo.InstanceStatus, Integer> counts = new HashMap<>();

        InstanceCountsResponse response = new InstanceCountsResponse(counts);

        assertThat(response.getUp(), is(0));
        assertThat(response.getDown(), is(0));
        assertThat(response.getStarting(), is(0));
        assertThat(response.getOutOfService(), is(0));
        assertThat(response.getUnknown(), is(0));
        assertThat(response.getTotal(), is(0));
    }

    @Test
    public void testInstanceCountsResponse_gettersReturnCorrectValues() {
        Map<InstanceInfo.InstanceStatus, Integer> counts = new HashMap<>();
        counts.put(InstanceInfo.InstanceStatus.UP, 10);
        counts.put(InstanceInfo.InstanceStatus.DOWN, 3);
        counts.put(InstanceInfo.InstanceStatus.STARTING, 2);
        counts.put(InstanceInfo.InstanceStatus.OUT_OF_SERVICE, 1);
        counts.put(InstanceInfo.InstanceStatus.UNKNOWN, 4);

        InstanceCountsResponse response = new InstanceCountsResponse(counts);

        assertThat(response.getUp(), is(10));
        assertThat(response.getDown(), is(3));
        assertThat(response.getStarting(), is(2));
        assertThat(response.getOutOfService(), is(1));
        assertThat(response.getUnknown(), is(4));
        assertThat(response.getTotal(), is(20));
    }
}
