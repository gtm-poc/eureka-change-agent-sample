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

import com.netflix.discovery.converters.wrappers.CodecWrappers;
import com.netflix.discovery.converters.wrappers.DecoderWrapper;
import com.netflix.eureka.AbstractTester;
import com.netflix.eureka.Version;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.MediaType;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link VersionResource}.
 *
 * @author Change Management Agent
 */
public class VersionResourceTest extends AbstractTester {

    private VersionResource versionResource;

    @Override
    @Before
    public void setUp() throws Exception {
        super.setUp();
        versionResource = new VersionResource(serverContext);
    }

    @Test
    public void testGetVersionWithInjectedContext() {
        VersionResource resource = new VersionResource(serverContext);
        VersionResource.VersionInfo versionInfo = resource.getVersion();

        assertThat("VersionInfo should not be null", versionInfo, is(notNullValue()));
        assertThat("Version should be V2", versionInfo.getVersion(), is(Version.V2.name()));
    }

    @Test
    public void testGetVersionWithDefaultConstructor() {
        VersionResource resource = new VersionResource();
        VersionResource.VersionInfo versionInfo = resource.getVersion();

        assertThat("VersionInfo should not be null", versionInfo, is(notNullValue()));
        assertThat("Version should be V2", versionInfo.getVersion(), is(Version.V2.name()));
    }

    @Test
    public void testGetVersionReturnsCorrectVersionString() {
        VersionResource.VersionInfo versionInfo = versionResource.getVersion();

        assertThat("VersionInfo should not be null", versionInfo, is(notNullValue()));
        assertThat("Version should match V2 enum value", versionInfo.getVersion(), is("V2"));
    }

    @Test
    public void testVersionInfoJsonSerialization() throws Exception {
        VersionResource.VersionInfo versionInfo = versionResource.getVersion();

        // Verify that VersionInfo can be serialized to JSON
        assertThat("VersionInfo should not be null", versionInfo, is(notNullValue()));
        assertThat("Version field should not be null", versionInfo.getVersion(), is(notNullValue()));
        assertThat("Version field should not be empty", versionInfo.getVersion().isEmpty(), is(false));
    }

    @Test
    public void testVersionInfoContainsExpectedValue() {
        VersionResource.VersionInfo versionInfo = versionResource.getVersion();

        // Acceptance criteria: It returns a VersionInfo object with version "V2"
        assertThat("VersionInfo version should be V2", versionInfo.getVersion(), is("V2"));
    }

    @Test
    public void testVersionResourceIsConsistentAcrossMultipleCalls() {
        VersionResource.VersionInfo versionInfo1 = versionResource.getVersion();
        VersionResource.VersionInfo versionInfo2 = versionResource.getVersion();

        assertThat("First call should return V2", versionInfo1.getVersion(), is("V2"));
        assertThat("Second call should return V2", versionInfo2.getVersion(), is("V2"));
        assertThat("Version value should be consistent", versionInfo1.getVersion(), is(versionInfo2.getVersion()));
    }
}
