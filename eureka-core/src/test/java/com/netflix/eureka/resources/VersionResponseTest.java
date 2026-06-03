package com.netflix.eureka.resources;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link VersionResponse} POJO.
 *
 * @author Change Management Agent
 */
public class VersionResponseTest {
    
    @Test
    public void testVersionResponseCreation() {
        VersionResponse response = new VersionResponse("V2");
        
        assertThat(response, is(notNullValue()));
        assertThat(response.getVersion(), is("V2"));
    }
    
    @Test
    public void testVersionResponseWithV1() {
        VersionResponse response = new VersionResponse("V1");
        
        assertThat(response, is(notNullValue()));
        assertThat(response.getVersion(), is("V1"));
    }
    
    @Test
    public void testVersionResponseJsonSerialization() throws Exception {
        VersionResponse response = new VersionResponse("V2");
        ObjectMapper mapper = new ObjectMapper();
        
        String json = mapper.writeValueAsString(response);
        
        assertThat(json, is(notNullValue()));
        assertThat(json.contains("\"version\""), is(true));
        assertThat(json.contains("\"V2\""), is(true));
        
        // Verify exact format: {"version":"V2"}
        assertThat(json, is("{\"version\":\"V2\"}"));
    }
    
    @Test
    public void testVersionResponseJsonDeserialization() throws Exception {
        String json = "{\"version\":\"V2\"}";
        ObjectMapper mapper = new ObjectMapper();
        
        VersionResponse response = mapper.readValue(json, VersionResponse.class);
        
        assertThat(response, is(notNullValue()));
        assertThat(response.getVersion(), is("V2"));
    }
    
    @Test
    public void testVersionResponseSetVersion() {
        VersionResponse response = new VersionResponse();
        response.setVersion("V1");
        
        assertThat(response.getVersion(), is("V1"));
    }
    
    @Test
    public void testVersionResponseNoArgConstructor() {
        // Jersey/Jackson requires a no-arg constructor
        VersionResponse response = new VersionResponse();
        
        assertThat(response, is(notNullValue()));
    }
}
