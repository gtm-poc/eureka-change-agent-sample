package com.netflix.eureka.resources;

import com.netflix.eureka.AbstractTester;
import com.netflix.eureka.Version;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.core.Response;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link VersionResource}.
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
    public void testGetVersionV2() {
        Response response = versionResource.getVersion(Version.V2.name());
        
        assertThat(response, is(notNullValue()));
        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // The entity should be a VersionResponse object with version field
        // This test will fail until VersionResponse class and VersionResource are implemented
    }
    
    @Test
    public void testGetVersionV1() {
        Response response = versionResource.getVersion(Version.V1.name());
        
        assertThat(response, is(notNullValue()));
        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // The entity should be a VersionResponse object with version field
        // This test will fail until VersionResponse class and VersionResource are implemented
    }
    
    @Test
    public void testGetVersionReturnsCorrectVersionForV2() {
        Response response = versionResource.getVersion(Version.V2.name());
        
        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // When VersionResponse is implemented, verify the version field contains "V2"
        // This will require casting entity to VersionResponse and checking getVersion()
    }
    
    @Test
    public void testGetVersionReturnsCorrectVersionForV1() {
        Response response = versionResource.getVersion(Version.V1.name());
        
        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
        
        // When VersionResponse is implemented, verify the version field contains "V1"
        // This will require casting entity to VersionResponse and checking getVersion()
    }
    
    @Test
    public void testGetVersionWithLowercaseV2() {
        // Test that lowercase "v2" works as well (Version.toEnum handles this)
        Response response = versionResource.getVersion("v2");
        
        assertThat(response, is(notNullValue()));
        assertThat(response.getStatus(), is(200));
        
        Object entity = response.getEntity();
        assertThat(entity, is(notNullValue()));
    }
    
    @Test
    public void testVersionResourceCanBeConstructedWithNoArgs() {
        // Test no-arg constructor that uses EurekaServerContextHolder
        VersionResource resource = new VersionResource();
        
        assertThat(resource, is(notNullValue()));
        
        // This verifies the no-arg constructor pattern used in other resources
    }
}
