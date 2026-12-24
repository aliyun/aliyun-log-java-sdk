package com.aliyun.openservices.log;

import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.log.common.ProjectQuota;
import com.aliyun.openservices.log.exception.LogException;
import com.aliyun.openservices.log.response.GetProjectResponse;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class GetProjectResponseTest {
    @Test
    public void testProjectQuotaMatchesServiceResponse() throws LogException {
        JSONObject body = JSONObject.parseObject("{\"quota\":{"
                + "\"logstore\":200,\"shard\":400,\"config\":200,\"machineGroup\":200,"
                + "\"dashboard\":200,\"chart\":200,\"savedsearch\":100,\"ETL\":100,\"domain\":10,"
                + "\"export\":100,\"ingestion\":100,\"alert\":100,\"report\":100,\"scheduledSQL\":100,"
                + "\"storeView\":10,\"storeViewStore\":50,\"materializedView\":100,\"sessionStore\":50,"
                + "\"apiKey\":10,\"ingestProcessor\":100,\"consumeProcessor\":100,\"downloadJob\":500,"
                + "\"writeSizePerMin\":100000000000,\"writeQpsPerMin\":600000,\"readQpsPerMin\":600000,"
                + "\"metaWritePerMin\":1000,\"metaReadPerMin\":5000}}");
        GetProjectResponse response = new GetProjectResponse(Collections.emptyMap());
        response.FromJsonObject(body);

        ProjectQuota quota = response.getQuota();
        assertEquals(10, quota.getStoreView());
        assertEquals(50, quota.getStoreViewStore());
        assertEquals(10, quota.getDomain());
        assertEquals(100, quota.getETL());
        assertEquals(100000000000L, quota.getWriteSizePerMin());

        JSONObject expectedQuota = body.getJSONObject("quota");
        JSONObject serializedQuota = (JSONObject) JSONObject.toJSON(quota);
        assertEquals(expectedQuota.size(), serializedQuota.size());
        for (String key : expectedQuota.keySet()) {
            String serializedKey = "ETL".equals(key) ? "eTL" : key;
            assertEquals(key, expectedQuota.getLongValue(key), serializedQuota.getLongValue(serializedKey));
        }
    }

    @Test
    public void testQuotaFieldsDefaultToZeroWhenMissing() throws LogException {
        GetProjectResponse response = new GetProjectResponse(Collections.emptyMap());
        response.FromJsonObject(JSONObject.parseObject("{\"quota\":{\"shard\":400}}"));

        ProjectQuota quota = response.getQuota();
        JSONObject serializedQuota = (JSONObject) JSONObject.toJSON(quota);
        for (Map.Entry<String, Object> entry : serializedQuota.entrySet()) {
            assertEquals(entry.getKey(), "shard".equals(entry.getKey()) ? 400L : 0L,
                    ((Number) entry.getValue()).longValue());
        }
    }

    @Test
    public void testQuotaIsNullWhenMissing() throws LogException {
        GetProjectResponse response = new GetProjectResponse(Collections.emptyMap());
        response.FromJsonObject(new JSONObject());

        assertNull(response.getQuota());
    }
}
