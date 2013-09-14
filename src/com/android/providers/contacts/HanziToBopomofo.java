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

import android.text.TextUtils;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Locale;

/**
 * An object to convert Chinese character to its corresponding Bopomofo string.
 */
public final class HanziToBopomofo {

    private static boolean sHasTaiwanCollator = false;

    static {
        // if no taiwan exist, get() will return empty list.
        for (Locale tlocale : Collator.getAvailableLocales()) {
            if (tlocale.equals(Locale.TAIWAN)) {
                sHasTaiwanCollator = true;
                break;
            }
        }
    }

    private HanziToBopomofo() {
    }

    /**
     * Convert the input to a array of tokens. The sequence of ASCII or Unknown
     * characters without space will be put into a Token, One Hanzi character
     * which has bopomofo will be treated as a Token.
     */
    public static ArrayList<Token> get(final String input) {
        if (!sHasTaiwanCollator || TextUtils.isEmpty(input)) {
            // return an empty arraylist
            return new ArrayList<Token>();
        }
        // define max posible capacity
        final int MAX_NAME_CAPACITY = 50;

        // define capcacity according to input length.
        final ArrayList<Token> tokens = new ArrayList<Token>(input.length());
        final StringBuilder sb = new StringBuilder(MAX_NAME_CAPACITY);
        int tokenType = Token.LATIN;

        // Go through the input, create a new token when
        // a. Token type changed
        // b. Get the Pinyin of current charater.
        // c. current character is space.
        for (char character : input.toCharArray()) {
            if (character == ' ') {
                if (sb.length() > 0) {
                    addTokenFromStringBuilder(tokens, tokenType, sb);
                }
            } else if (character < 256) {
                if (tokenType != Token.LATIN && sb.length() > 0) {
                    addTokenFromStringBuilder(tokens, tokenType, sb);
                }
                tokenType = Token.LATIN;
                sb.append(character);
            } else if (character < CodeTableBopomofo.MIN_CHAR
                    || character > CodeTableBopomofo.MAX_CHAR) {
                if (tokenType != Token.UNKNOWN && sb.length() > 0) {
                    addTokenFromStringBuilder(tokens, tokenType, sb);
                }
                tokenType = Token.UNKNOWN;
                sb.append(character);
            } else {
                Token t = new Token(Token.BOPOMOFO, Character.toString(character),
                        CodeTableBopomofo.getBopomofoString(character));

                if (sb.length() > 0) {
                    addTokenFromStringBuilder(tokens, tokenType, sb);
                }
                tokens.add(t);
                tokenType = Token.BOPOMOFO;
            }
        }
        if (sb.length() > 0) {
            addTokenFromStringBuilder(tokens, tokenType, sb);
        }
        return tokens;
    }

    private static void addTokenFromStringBuilder(ArrayList<Token> tokens, int tokenType,
            StringBuilder sb) {
        String strSb = sb.toString();
        tokens.add(new Token(tokenType, strSb, strSb));
        sb.setLength(0);
    }
}
