/*
 * Copyright (C) 2014 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.android.providers.contacts;

import android.provider.ContactsContract.FullNameStyle;
import android.test.AndroidTestCase;
import android.test.suitebuilder.annotation.SmallTest;

import java.text.Collator;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;

@SmallTest
public class ContactTWLocaleUtilsTest extends AndroidTestCase {
    private static final String LATIN_NAME = "John Smith";

    private static final String CHINESE_NAME = "\u7C73\u5170";

    private static final String CHINESETW_LATIN_MIX_NAME_1 = "D\u7C73\u5170";

    private static final String CHINESETW_LATIN_MIX_NAME_2 = "MARY \u7C73\u5170";

    private static final String[] CHINESE_NAME_KEY = {
            "\u5170", "\u7C73\u5170", "ㄌㄢ", "ㄇㄧㄌㄢ", "ㄌ", "ㄇㄌ"
    };

    private static final String[] CHINESETW_LATIN_MIX_NAME_1_KEY = {
            "\u5170", "\u7C73\u5170", "D \u7C73\u5170", "ㄌㄢ", "ㄇㄧㄌㄢ", "ㄌ", "ㄇㄌ", "D ㄇㄧㄌㄢ", "Dㄇㄌ"
    };

    private static final String[] CHINESETW_LATIN_MIX_NAME_2_KEY = {
            "\u5170", "\u7C73\u5170", "MARY \u7C73\u5170", "ㄌㄢ", "ㄇㄧㄌㄢ", "MARY ㄇㄧㄌㄢ", "ㄌ", "ㄇㄌ",
            "Mㄇㄌ"
    };

    private static final String[] LATIN_NAME_KEY = {
            "John Smith", "Smith", "JS", "S"
    };

    private ContactLocaleUtils mContactLocaleUtils;

    private Locale mOldLocale;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mContactLocaleUtils = ContactLocaleUtils.getIntance();
        mOldLocale = Locale.getDefault();
    }

    @Override
    protected void tearDown() throws Exception {
        Locale.setDefault(mOldLocale);
        super.tearDown();
    }

    public void testTWContactLocaleUtilsBase() throws Exception {
        Locale.setDefault(Locale.ENGLISH);
        assertEquals(mContactLocaleUtils.getSortKey(LATIN_NAME, FullNameStyle.UNDEFINED),
                LATIN_NAME);
        assertNull(mContactLocaleUtils.getNameLookupKeys(LATIN_NAME, FullNameStyle.UNDEFINED));
    }

    public void testChineseTWContactLocaleUtils() throws Exception {
        Locale.setDefault(Locale.TRADITIONAL_CHINESE);

        // if no taiwan exist, testcase will not be excuted.
        if (!hasTWChineseCollator()) {
            return;
        }

        assertTrue(mContactLocaleUtils.getSortKey(CHINESE_NAME, FullNameStyle.CHINESE)
                .equalsIgnoreCase("ㄇㄧ 米 ㄌㄢ 兰"));

        assertTrue(mContactLocaleUtils
                .getSortKey(CHINESETW_LATIN_MIX_NAME_1, FullNameStyle.CHINESE).equalsIgnoreCase(
                        "D ㄇㄧ 米 ㄌㄢ 兰"));

        assertTrue(mContactLocaleUtils
                .getSortKey(CHINESETW_LATIN_MIX_NAME_2, FullNameStyle.CHINESE).equalsIgnoreCase(
                        "MARY ㄇㄧ 米 ㄌㄢ 兰"));

        Iterator<String> keys = mContactLocaleUtils.getNameLookupKeys(CHINESE_NAME,
                FullNameStyle.CHINESE);
        verifyKeys(keys, CHINESE_NAME_KEY);

        keys = mContactLocaleUtils.getNameLookupKeys(CHINESETW_LATIN_MIX_NAME_1,
                FullNameStyle.CHINESE);
        verifyKeys(keys, CHINESETW_LATIN_MIX_NAME_1_KEY);

        keys = mContactLocaleUtils.getNameLookupKeys(CHINESETW_LATIN_MIX_NAME_2,
                FullNameStyle.CHINESE);
        verifyKeys(keys, CHINESETW_LATIN_MIX_NAME_2_KEY);
    }

    private void verifyKeys(final Iterator<String> resultKeys, final String[] expectedKeys)
            throws Exception {
        HashSet<String> allKeys = new HashSet<String>();
        while (resultKeys.hasNext()) {
            allKeys.add(resultKeys.next());
        }
        assertEquals(allKeys, new HashSet<String>(Arrays.asList(expectedKeys)));
    }

    private boolean hasTWChineseCollator() {
        // if no taiwan exist, testcase will not be excuted.
        final Locale locale[] = Collator.getAvailableLocales();
        for (int i = 0; i < locale.length; i++) {
            if (locale[i].equals(Locale.TRADITIONAL_CHINESE)) {
                return true;
            }
        }
        return false;
    }
}
