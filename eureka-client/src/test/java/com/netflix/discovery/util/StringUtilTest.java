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

package com.netflix.discovery.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * Unit tests for {@link StringUtil#join(String...)}.
 * Tests cover BUG-301: null and blank entries must be filtered out.
 */
public class StringUtilTest {

    // -----------------------------------------------------------------------
    // SMOKE: existing behaviour that must remain unchanged
    // -----------------------------------------------------------------------

    /** SMOKE: null varargs → null (pre-existing contract). */
    @Test
    public void joinNullArray_returnsNull() {
        Assert.assertNull(StringUtil.join((String[]) null));
    }

    /** SMOKE: empty varargs → null (pre-existing contract). */
    @Test
    public void joinEmptyArray_returnsNull() {
        Assert.assertNull(StringUtil.join());
    }

    /** SMOKE: all valid values are joined with commas (pre-existing contract). */
    @Test
    public void joinAllValid_returnsCommaSeparated() {
        Assert.assertEquals("a,b", StringUtil.join("a", "b"));
    }

    /** SMOKE: single valid value → that value with no leading/trailing comma. */
    @Test
    public void joinSingleValid_returnsThatValue() {
        Assert.assertEquals("us-east-1", StringUtil.join("us-east-1"));
    }

    // -----------------------------------------------------------------------
    // New behaviour: null / blank filtering (BUG-301)
    // -----------------------------------------------------------------------

    /** Null entry appended after a valid entry must be dropped. */
    @Test
    public void joinValidThenNull_returnsValidOnly() {
        Assert.assertEquals("us-east-1", StringUtil.join(new String[] { "us-east-1", null }));
    }

    /** Null entry prepended before a valid entry must be dropped. */
    @Test
    public void joinNullThenValid_returnsValidOnly() {
        Assert.assertEquals("us-east-1", StringUtil.join(new String[] { null, "us-east-1" }));
    }

    /** Empty-string entry mixed with a valid entry must be dropped. */
    @Test
    public void joinValidThenEmptyString_returnsValidOnly() {
        Assert.assertEquals("us-east-1", StringUtil.join("us-east-1", ""));
    }

    /** Blank (whitespace-only) entry mixed with a valid entry must be dropped. */
    @Test
    public void joinValidThenBlank_returnsValidOnly() {
        Assert.assertEquals("us-east-1", StringUtil.join("us-east-1", "  "));
    }

    /** Single null entry → null (no usable regions remain). */
    @Test
    public void joinSingleNull_returnsNull() {
        String[] singleNull = new String[] { null };
        Assert.assertNull(StringUtil.join(singleNull));
    }

    /** All null entries → null (no usable regions remain). */
    @Test
    public void joinAllNull_returnsNull() {
        String[] allNulls = new String[] { null, null };
        Assert.assertNull(StringUtil.join(allNulls));
    }

    /** All blank entries → null (no usable regions remain). */
    @Test
    public void joinAllBlank_returnsNull() {
        Assert.assertNull(StringUtil.join("", "   "));
    }

    /** Multiple valid entries mixed with nulls and blanks → only valid entries joined. */
    @Test
    public void joinMixedValidNullBlank_returnsOnlyValidJoined() {
        Assert.assertEquals("us-east-1,eu-west-1",
                StringUtil.join(new String[] { "us-east-1", null, "eu-west-1", "" }));
    }
}
