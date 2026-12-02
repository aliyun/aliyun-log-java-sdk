package com.aliyun.openservices.log;

import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.log.common.Consts;
import com.aliyun.openservices.log.http.client.HttpMethod;
import com.aliyun.openservices.log.http.comm.ResponseMessage;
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
                assertEquals(100, json.get("from"));
                assertEquals(200, json.get("to"));
                assertEquals("主题", json.get("topic"));
                assertEquals("a & b", json.get("query"));
                assertEquals(false, json.get("accurate"));
                assertEquals(60, json.get("interval"));
                assertFalse(json.containsKey("reverse"));
                assertFalse(json.containsKey("type"));
                ResponseMessage response = new ResponseMessage();
                response.SetBody(("{\"histograms\":[{\"from\":100,\"to\":200,\"count\":7,\"progress\":\"Complete\"}],"
                        + "\"meta\":{\"count\":7,\"progress\":\"Complete\",\"scanBytes\":123}}")
                        .getBytes(StandardCharsets.UTF_8));
                return response;
            }
        };
        try {
            GetHistogramsRequest request = new GetHistogramsRequest("project", "store", "主题", "a & b", 100, 200, false);
            request.SetParam("interval", "60");
            GetHistogramsResponse response = client.GetHistograms(request);
            assertTrue(response.IsCompleted());
            assertEquals(123, response.GetScanBytes());
            assertEquals(7, response.GetTotalCount());
            assertEquals(1, response.GetHistograms().size());
        } finally {
            client.shutdown();
        }
    }
}
