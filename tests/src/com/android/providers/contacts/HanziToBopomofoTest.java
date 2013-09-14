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

import com.android.providers.contacts.HanziToPinyin.Token;

import android.test.suitebuilder.annotation.SmallTest;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

import junit.framework.TestCase;

@SmallTest
public class HanziToBopomofoTest extends TestCase {
    private final static String ONE_BOPOMOFO = "\u7C73";
    private final static String TWO_BOPOMOFO = "\u7C73\u5170";
    private final static String ASSIC = "test";
    private final static String ONE_UNKNOWN = "\uFF71";
    private final static String MISC = "test\u7C73   Test with space\uFF71\uFF71\u7C73";

    @SmallTest
    public void testGetToken() throws Exception {
        // if no taiwan exist, testcase will not be excuted.
        if (!Arrays.asList(Collator.getAvailableLocales()).contains(Locale.TRADITIONAL_CHINESE)) {
            return;
        }
        ArrayList<Token> tokens = HanziToBopomofo.get(ONE_BOPOMOFO);
        assertEquals(tokens.size(), 1);
        assertEquals(tokens.get(0).type, Token.BOPOMOFO);
        assertTrue(tokens.get(0).target.equalsIgnoreCase("ㄇㄧ"));

        tokens = HanziToBopomofo.get(TWO_BOPOMOFO);
        assertEquals(tokens.size(), 2);
        assertEquals(tokens.get(0).type, Token.BOPOMOFO);
        assertEquals(tokens.get(1).type, Token.BOPOMOFO);
        assertTrue(tokens.get(0).target.equalsIgnoreCase("ㄇㄧ"));
        assertTrue(tokens.get(1).target.equalsIgnoreCase("ㄌㄢ"));

        tokens = HanziToBopomofo.get(ASSIC);
        assertEquals(tokens.size(), 1);
        assertEquals(tokens.get(0).type, Token.LATIN);

        tokens = HanziToBopomofo.get(ONE_UNKNOWN);
        assertEquals(tokens.size(), 1);
        assertEquals(tokens.get(0).type, Token.UNKNOWN);

        tokens = HanziToBopomofo.get(MISC);
        assertEquals(tokens.size(), 7);
        assertEquals(tokens.get(0).type, Token.LATIN);
        assertEquals(tokens.get(1).type, Token.BOPOMOFO);
        assertEquals(tokens.get(2).type, Token.LATIN);
        assertEquals(tokens.get(3).type, Token.LATIN);
        assertEquals(tokens.get(4).type, Token.LATIN);
        assertEquals(tokens.get(5).type, Token.UNKNOWN);
        assertEquals(tokens.get(6).type, Token.BOPOMOFO);
    }
}
