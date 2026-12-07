package com.aliyun.openservices.log;

import com.aliyun.openservices.log.common.Consts;
import com.aliyun.openservices.log.exception.LogException;
import com.aliyun.openservices.log.http.client.HttpMethod;
import com.aliyun.openservices.log.http.comm.ResponseMessage;
import com.aliyun.openservices.log.internal.ErrorCodes;
import com.aliyun.openservices.log.internal.json.JSONObject;
import com.aliyun.openservices.log.request.GetHistogramsRequest;
import com.aliyun.openservices.log.response.GetHistogramsResponse;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.Assert.*;

public class GetHistogramsClientTest {
    @Test
    public void postsTypedParametersAndReadsResponseMetadata() throws Exception {
        Client client = new Client("https://example.com", "id", "secret") {
            @Override
            protected ResponseMessage SendData(String project, HttpMethod method, String uri,
                                               Map<String, String> params, Map<String, String> headers, byte[] body) {
                assertEquals(HttpMethod.POST, method);
                assertEquals("/logstores/store/histograms", uri);
                assertTrue(params.isEmpty());
                assertEquals("application/json", headers.get(Consts.CONST_CONTENT_TYPE));
                assertEquals(String.valueOf(body.length), headers.get(Consts.CONST_X_SLS_BODYRAWSIZE));
                JSONObject json = JSONObject.parseObject(new String(body, StandardCharsets.UTF_8));
                assertEquals(100, json.getIntValue("from"));
                assertEquals(200, json.getIntValue("to"));
                assertEquals("主题", json.getString("topic"));
                assertEquals("a & b", json.getString("query"));
                assertEquals(Boolean.FALSE, json.getBoolean("accurate"));
                assertEquals(60, json.getIntValue("interval"));
                assertFalse(json.containsKey("reverse"));
                assertFalse(json.containsKey("type"));
                ResponseMessage response = new ResponseMessage();
                response.SetBody(("{\"histograms\":[{\"from\":100,\"to\":200,\"count\":7,\"progress\":\"Complete\"}],"
                        + "\"meta\":{\"count\":7,\"progress\":\"Complete\",\"scanBytes\":123,\"mode\":1}}")
                        .getBytes(StandardCharsets.UTF_8));
                return response;
            }
        };
        try {
            GetHistogramsRequest request = new GetHistogramsRequest("project", "store", "主题", "a & b", 100, 200, false);
            request.SetParam("interval", "60");
            request.SetParam("shard", "");
            GetHistogramsResponse response = client.GetHistograms(request);
            assertTrue(response.IsCompleted());
            assertEquals(123, response.GetScanBytes());
            assertEquals(7, response.GetTotalCount());
            assertEquals("1", response.GetHeader("x-log-querymode"));
            assertEquals("7", response.GetHeader(Consts.CONST_X_SLS_COUNT));
            assertEquals(1, response.GetHistograms().size());
        } finally {
            client.shutdown();
        }
    }

    @Test
    public void rejectsMissingMetaOrHistograms() throws Exception {
        Client client = new Client("https://example.com", "id", "secret") {
            @Override
            protected ResponseMessage SendData(String project, HttpMethod method, String uri,
                                               Map<String, String> params, Map<String, String> headers, byte[] body) {
                ResponseMessage response = new ResponseMessage();
                response.addHeader(Consts.CONST_X_SLS_REQUESTID, "req-1");
                response.SetBody("{\"histograms\":[]}".getBytes(StandardCharsets.UTF_8));
                return response;
            }
        };
        try {
            GetHistogramsRequest request = new GetHistogramsRequest("project", "store", "", "*", 100, 200);
            try {
                client.GetHistograms(request);
                fail("Expected LogException for missing meta");
            } catch (LogException ex) {
                assertEquals(ErrorCodes.BAD_RESPONSE, ex.GetErrorCode());
                assertEquals("req-1", ex.GetRequestId());
            }
        } finally {
            client.shutdown();
        }
    }
}
