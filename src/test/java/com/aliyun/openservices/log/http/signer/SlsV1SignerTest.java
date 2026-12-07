/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package com.aliyun.openservices.log.http.signer;

import com.aliyun.openservices.log.common.Consts;
import com.aliyun.openservices.log.common.auth.DefaultCredentials;
import com.aliyun.openservices.log.common.auth.StaticCredentialsProvider;
import com.aliyun.openservices.log.http.client.HttpMethod;
import org.apache.commons.codec.binary.Base64;
import org.junit.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;

public class SlsV1SignerTest {

    public static final String[][] TEST_HEX2MD5 = {
            {"20", "7215EE9C7D9DC229D2921A40E899EC5F"}, // " "
            {"6f6c735f73646b", "6130B39CFD626F8A4D48BFB3E44DAA79"}, // "ols_sdk"
            {"6d6435", "1BC29B36F623BA82AAF6724FD3B16718"}, // "md5"
            {"6b6c3338797353016b64220a0964736938", "802EAEB3D5AC8CBE65934997C0B83E4B"}, // "kl38ys\123\001kd\"\n\tdsi8"
            {"6b6c3338797353016b64220a090864736938", "04568016387F3BF053211F01CF55E52E"}, // "kl38ys\123\001kd\"\n\t\bdsi8"
            {"89", "2854272FEC044D0BDB16DE12CB62D07E"}, // "\211"
            {"6b6c333879735301896b64220a090864736938", "F2A4958FB6C4CCB82B129512BBB98205"}, // "kl38ys\123\001\211kd\"\n\t\bdsi8"
            {"6b6c33387973530001896b64220a090864736938", "344676963785D56724F5B8228F9B2B69"} // "kl38ys\123\000\001\211kd\"\n\t\bdsi8"
    };

    /**
     * @param str hexadecimal string without leading "0x"
     * @return byte array: group each two contiguous characters as a byte
     */
    private byte[] hex2Byte(String str) {
        if (str == null) {
            return null;
        }

        int len = str.length();

        if (len == 0) {
            return null;
        }
        if (len % 2 == 1) {
            str = "0" + str;
            ++len;
        }

        byte[] b = new byte[len / 2];
        try {
            for (int i = 0; i < str.length(); i += 2) {
                b[i / 2] = (byte) Integer
                        .decode("0X" + str.substring(i, i + 2)).intValue();
            }
            return b;
        } catch (Exception e) {
            return null;
        }
    }

    @Test
    public void testMd5Crypt() {
        for (String[] testCase : TEST_HEX2MD5) {
            assertEquals(testCase[1], SlsV1Signer.md5Crypt(hex2Byte(testCase[0])));
        }
    }

    @Test
    public void testUrlParametersToString() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("type", "log");
        params.put("topic", "topic_1");
        params.put("from", "1300");
        params.put("to", "1400");
        params.put("query", "sls query string");
        params.put("reverse", "true");
        String urlParam = "from=1300&query=sls query string&reverse=true&to=1400&topic=topic_1&type=log";
        assertEquals(urlParam, SlsV1Signer.urlParametersToString(params));
    }

    private static String hmacSha256Base64(String secret, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return new String(Base64.encodeBase64(mac.doFinal(data.getBytes(StandardCharsets.UTF_8))), StandardCharsets.UTF_8);
    }

    @Test
    public void testSignGetWithSha256() throws Exception {
        SlsV1Signer signer = new SlsV1Signer(new StaticCredentialsProvider(
                new DefaultCredentials("test-ak", "test-sk")));
        Map<String, String> headers = new HashMap<String, String>();
        headers.put(Consts.CONST_X_SLS_APIVERSION, Consts.DEFAULT_API_VESION);
        headers.put(Consts.CONST_X_SLS_BODYRAWSIZE, "0");
        Map<String, String> params = new HashMap<String, String>();

        signer.sign(HttpMethod.GET, headers, "/logstores", params, null);

        assertEquals("hmac-sha256", headers.get(Consts.CONST_X_SLS_SIGNATUREMETHOD));
        assertEquals("0", headers.get(Consts.CONST_CONTENT_LENGTH));
        String date = headers.get(Consts.CONST_DATE);
        String signStr = "GET\n\n\n" + date
                + "\nx-log-apiversion:0.6.0\nx-log-bodyrawsize:0\nx-log-signaturemethod:hmac-sha256\n/logstores";
        assertEquals("LOG test-ak:" + hmacSha256Base64("test-sk", signStr), headers.get(Consts.CONST_AUTHORIZATION));
    }

    @Test
    public void testSignPostWithBodyParamsAndStsTokenSha256() throws Exception {
        SlsV1Signer signer = new SlsV1Signer(new StaticCredentialsProvider(
                new DefaultCredentials("test-ak", "test-sk", "test-sts-token")));
        byte[] body = "{\"key\":\"value\"}".getBytes(StandardCharsets.UTF_8);
        Map<String, String> headers = new HashMap<String, String>();
        headers.put(Consts.CONST_CONTENT_TYPE, Consts.CONST_SLS_JSON);
        headers.put(Consts.CONST_X_SLS_APIVERSION, Consts.DEFAULT_API_VESION);
        headers.put(Consts.CONST_X_SLS_BODYRAWSIZE, String.valueOf(body.length));
        Map<String, String> params = new TreeMap<String, String>();
        params.put("type", "log");
        params.put("offset", "0");

        signer.sign(HttpMethod.POST, headers, "/logstores/demo/logs", params, body);

        assertEquals("hmac-sha256", headers.get(Consts.CONST_X_SLS_SIGNATUREMETHOD));
        assertEquals("test-sts-token", headers.get(Consts.CONST_X_ACS_SECURITY_TOKEN));
        String date = headers.get(Consts.CONST_DATE);
        String md5 = headers.get(Consts.CONST_CONTENT_MD5);
        String signStr = "POST\n" + md5 + "\napplication/json\n" + date
                + "\nx-acs-security-token:test-sts-token\nx-log-apiversion:0.6.0\nx-log-bodyrawsize:" + body.length
                + "\nx-log-signaturemethod:hmac-sha256\n/logstores/demo/logs?offset=0&type=log";
        assertEquals("LOG test-ak:" + hmacSha256Base64("test-sk", signStr), headers.get(Consts.CONST_AUTHORIZATION));
    }

}
