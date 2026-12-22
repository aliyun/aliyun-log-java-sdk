package com.aliyun.openservices.log;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.log.common.Consts;
import com.aliyun.openservices.log.common.LogtailPipelineConfig;
import com.aliyun.openservices.log.exception.LogException;
import com.aliyun.openservices.log.http.client.HttpMethod;
import com.aliyun.openservices.log.http.comm.ResponseMessage;
import com.aliyun.openservices.log.internal.ErrorCodes;
import com.aliyun.openservices.log.request.CreateLogtailPipelineConfigRequest;
import com.aliyun.openservices.log.request.DeleteLogtailPipelineConfigRequest;
import com.aliyun.openservices.log.request.GetLogtailPipelineConfigRequest;
import com.aliyun.openservices.log.request.ListLogtailPipelineConfigRequest;
import com.aliyun.openservices.log.request.UpdateLogtailPipelineConfigRequest;
import com.aliyun.openservices.log.response.CreateLogtailPipelineConfigResponse;
import com.aliyun.openservices.log.response.DeleteLogtailPipelineConfigResponse;
import com.aliyun.openservices.log.response.GetLogtailPipelineConfigResponse;
import com.aliyun.openservices.log.response.ListLogtailPipelineConfigResponse;
import com.aliyun.openservices.log.response.UpdateLogtailPipelineConfigResponse;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class LogtailPipelineConfigClientTest {

    private static final String PROJECT = "test-project";
    private static final String CONFIG_NAME = "test-pipeline-config";

    @Test
    public void testCreateWithFullPayloadAndConvenienceOverload() throws Exception {
        CapturingClient client = new CapturingClient();
        LogtailPipelineConfig config = buildFullConfig();

        CreateLogtailPipelineConfigResponse response = client.createLogtailPipelineConfig(
                new CreateLogtailPipelineConfigRequest(PROJECT, config));

        assertEquals("test-request-id", response.GetRequestId());
        assertEquals(PROJECT, client.project);
        assertEquals(HttpMethod.POST, client.method);
        assertEquals("/pipelineconfigs", client.resourceUri);
        assertTrue(client.parameters.isEmpty());
        assertEquals(Consts.CONST_SLS_JSON, client.headers.get(Consts.CONST_CONTENT_TYPE));
        assertEquals(String.valueOf(client.body.length), client.headers.get(Consts.CONST_X_SLS_BODYRAWSIZE));

        String rawBody = new String(client.body, StandardCharsets.UTF_8);
        assertFalse(rawBody.contains("$ref"));
        JSONObject body = JSONObject.parseObject(rawBody);
        assertEquals(CONFIG_NAME, body.getString("configName"));
        assertEquals("sample log line", body.getString("logSample"));
        assertEquals("filepath", body.getJSONObject("global").getString("TopicType"));
        assertEquals(1, body.getJSONArray("inputs").size());
        assertEquals(1, body.getJSONArray("processors").size());
        assertEquals(1, body.getJSONArray("aggregators").size());
        assertEquals(1, body.getJSONArray("flushers").size());
        assertEquals("task_example", body.getJSONObject("task").getString("Type"));
        assertFalse(body.containsKey("createTime"));
        assertFalse(body.containsKey("lastModifyTime"));

        // Convenience overload and minimal task-only config (omits unset optional fields)
        LogtailPipelineConfig taskOnly = new LogtailPipelineConfig("task-only-config");
        Map<String, Object> task = new LinkedHashMap<String, Object>();
        task.put("Type", "task_example");
        taskOnly.setTask(task);

        CreateLogtailPipelineConfigResponse convResponse = client.createLogtailPipelineConfig(PROJECT, taskOnly);
        assertEquals("test-request-id", convResponse.GetRequestId());
        assertEquals(HttpMethod.POST, client.method);
        assertEquals("/pipelineconfigs", client.resourceUri);
        JSONObject taskBody = JSONObject.parseObject(new String(client.body, StandardCharsets.UTF_8));
        assertEquals("task-only-config", taskBody.getString("configName"));
        assertEquals("task_example", taskBody.getJSONObject("task").getString("Type"));
        assertFalse(taskBody.containsKey("logSample"));
        assertFalse(taskBody.containsKey("global"));
        assertFalse(taskBody.containsKey("inputs"));
        assertFalse(taskBody.containsKey("processors"));
        assertFalse(taskBody.containsKey("aggregators"));
        assertFalse(taskBody.containsKey("flushers"));
        assertFalse(taskBody.containsKey("createTime"));
        assertFalse(taskBody.containsKey("lastModifyTime"));
    }

    @Test
    public void testCreateSerializesSharedNestedReferencesWithoutRefMarker() throws Exception {
        CapturingClient client = new CapturingClient();
        LogtailPipelineConfig config = new LogtailPipelineConfig(CONFIG_NAME);

        Map<String, Object> shared = new LinkedHashMap<String, Object>();
        shared.put("k", "v");

        Map<String, Object> input = new LinkedHashMap<String, Object>();
        input.put("Type", "input_file");
        input.put("Tags", shared);
        input.put("ExtraTags", shared);
        config.addInput(input);

        Map<String, Object> processor = new LinkedHashMap<String, Object>();
        processor.put("Type", "processor_parse_json_native");
        processor.put("Meta", shared);
        config.addProcessor(processor);

        client.createLogtailPipelineConfig(PROJECT, config);
        String rawBody = new String(client.body, StandardCharsets.UTF_8);
        assertFalse(rawBody.contains("$ref"));
        JSONObject body = JSONObject.parseObject(rawBody);
        assertEquals("v", body.getJSONArray("inputs").getJSONObject(0).getJSONObject("Tags").getString("k"));
        assertEquals("v", body.getJSONArray("inputs").getJSONObject(0).getJSONObject("ExtraTags").getString("k"));
        assertEquals("v", body.getJSONArray("processors").getJSONObject(0).getJSONObject("Meta").getString("k"));
    }

    @Test
    public void testDefaultConfigNameNullAndRejectsNullMapKeyAndArrayJson() throws Exception {
        LogtailPipelineConfig empty = new LogtailPipelineConfig();
        assertNull(empty.getConfigName());
        assertFalse(empty.toRequestJson().containsKey("configName"));

        empty.fromJsonString("{}");
        assertNull(empty.getConfigName());

        Map<String, Object> mapWithNullKey = new HashMap<String, Object>();
        mapWithNullKey.put(null, "value");
        try {
            empty.setGlobal(mapWithNullKey);
            fail("Expected IllegalArgumentException for null map key");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("map key"));
        }

        try {
            empty.fromJsonString("[]");
            fail("Expected LogException for JSON array string");
        } catch (LogException e) {
            assertEquals(ErrorCodes.BAD_RESPONSE, e.GetErrorCode());
        }
    }

    @Test
    public void testUpdateAndReadModifyWriteRoundTrip() throws Exception {
        CapturingClient client = new CapturingClient();
        String getJson = "{"
                + "\"configName\":\"" + CONFIG_NAME + "\","
                + "\"logSample\":\"old sample\","
                + "\"global\":{\"TopicType\":\"custom\",\"TopicFormat\":\"app\"},"
                + "\"inputs\":[{\"Type\":\"input_file\",\"FilePaths\":[\"/var/log/*.log\"]}],"
                + "\"flushers\":[{\"Type\":\"flusher_sls\",\"Logstore\":\"test-logstore\"}],"
                + "\"createTime\":1700000000000,"
                + "\"lastModifyTime\":1700000005000"
                + "}";
        client.setResponseBody(getJson);

        GetLogtailPipelineConfigResponse getResponse = client.getLogtailPipelineConfig(PROJECT, CONFIG_NAME);
        LogtailPipelineConfig loaded = getResponse.getConfig();
        assertEquals(1700000000000L, loaded.getCreateTime());
        assertEquals(1700000005000L, loaded.getLastModifyTime());

        loaded.setLogSample("new sample");
        client.setResponseBody("{}");
        UpdateLogtailPipelineConfigResponse updateResponse = client.updateLogtailPipelineConfig(
                new UpdateLogtailPipelineConfigRequest(PROJECT, loaded));

        assertEquals("test-request-id", updateResponse.GetRequestId());
        assertEquals(HttpMethod.PUT, client.method);
        assertEquals("/pipelineconfigs/" + CONFIG_NAME, client.resourceUri);
        assertEquals(Consts.CONST_SLS_JSON, client.headers.get(Consts.CONST_CONTENT_TYPE));
        assertEquals(String.valueOf(client.body.length), client.headers.get(Consts.CONST_X_SLS_BODYRAWSIZE));

        JSONObject updateBody = JSONObject.parseObject(new String(client.body, StandardCharsets.UTF_8));
        assertEquals(CONFIG_NAME, updateBody.getString("configName"));
        assertEquals("new sample", updateBody.getString("logSample"));
        assertEquals("custom", updateBody.getJSONObject("global").getString("TopicType"));
        assertEquals("input_file", updateBody.getJSONArray("inputs").getJSONObject(0).getString("Type"));
        assertEquals("flusher_sls", updateBody.getJSONArray("flushers").getJSONObject(0).getString("Type"));
        assertFalse(updateBody.containsKey("createTime"));
        assertFalse(updateBody.containsKey("lastModifyTime"));

        // Convenience overload
        client.updateLogtailPipelineConfig(PROJECT, loaded);
        assertEquals(HttpMethod.PUT, client.method);
        assertEquals("/pipelineconfigs/" + CONFIG_NAME, client.resourceUri);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testGetParsesPureJdkTypesAndDisablesAutoType() throws Exception {
        CapturingClient client = new CapturingClient();
        String responseJson = "{"
                + "\"configName\":\"" + CONFIG_NAME + "\","
                + "\"logSample\":\"127.0.0.1 - GET /\","
                + "\"global\":{\"EnableTimestampNanosecond\":true,\"@type\":\"java.lang.RuntimeException\"},"
                + "\"inputs\":[{\"Type\":\"input_file\",\"FilePaths\":[\"/var/log/*.log\"],"
                + "\"Nested\":{\"inner\":1,\"@type\":\"com.example.Ignored\"}}],"
                + "\"processors\":[{\"Type\":\"processor_parse_json_native\",\"SourceKey\":\"content\"}],"
                + "\"aggregators\":[{\"Type\":\"aggregator_default\"}],"
                + "\"flushers\":[{\"Type\":\"flusher_sls\",\"Logstore\":\"test-logstore\"}],"
                + "\"task\":{\"Type\":\"task_example\"},"
                + "\"createTime\":1655176807123,"
                + "\"lastModifyTime\":1655176899456"
                + "}";
        client.setResponseBody(responseJson);

        GetLogtailPipelineConfigResponse response = client.getLogtailPipelineConfig(
                new GetLogtailPipelineConfigRequest(PROJECT, CONFIG_NAME));

        assertEquals(HttpMethod.GET, client.method);
        assertEquals("/pipelineconfigs/" + CONFIG_NAME, client.resourceUri);
        assertEquals("test-request-id", response.GetRequestId());

        LogtailPipelineConfig config = response.getConfig();
        assertNotNull(config);
        assertEquals(CONFIG_NAME, config.getConfigName());
        assertEquals("127.0.0.1 - GET /", config.getLogSample());
        assertEquals(1655176807123L, config.getCreateTime());
        assertEquals(1655176899456L, config.getLastModifyTime());

        // Verify pure JDK collection types (no FastJSON leakage)
        assertEquals(LinkedHashMap.class, config.getGlobal().getClass());
        assertEquals(ArrayList.class, config.getInputs().getClass());
        assertEquals(LinkedHashMap.class, config.getInputs().get(0).getClass());
        assertEquals(ArrayList.class, config.getInputs().get(0).get("FilePaths").getClass());
        assertEquals(LinkedHashMap.class, config.getInputs().get(0).get("Nested").getClass());
        assertEquals(ArrayList.class, config.getProcessors().getClass());
        assertEquals(ArrayList.class, config.getAggregators().getClass());
        assertEquals(ArrayList.class, config.getFlushers().getClass());
        assertEquals(LinkedHashMap.class, config.getTask().getClass());
        assertFalse(config.getGlobal() instanceof JSONObject);
        assertFalse(((Object) config.getInputs()) instanceof JSONArray);
        assertFalse(config.getInputs().get(0) instanceof JSONObject);
        assertFalse(config.getInputs().get(0).get("FilePaths") instanceof JSONArray);
        assertFalse(config.getInputs().get(0).get("Nested") instanceof JSONObject);
        assertFalse(((Object) config.getProcessors()) instanceof JSONArray);
        assertFalse(((Object) config.getAggregators()) instanceof JSONArray);
        assertFalse(((Object) config.getFlushers()) instanceof JSONArray);
        assertFalse(config.getTask() instanceof JSONObject);

        // Verify @type preserved as normal string key
        assertEquals("java.lang.RuntimeException", config.getGlobal().get("@type"));
        Map<String, Object> nested = (Map<String, Object>) config.getInputs().get(0).get("Nested");
        assertEquals("com.example.Ignored", nested.get("@type"));
        assertEquals(1, nested.get("inner"));
        List<Object> filePaths = (List<Object>) config.getInputs().get(0).get("FilePaths");
        assertEquals(Collections.singletonList("/var/log/*.log"), filePaths);
    }

    @Test
    public void testGetInvalidResponsesThrowBadResponseWithRequestId() {
        String[] badBodies = {
                null,
                "",
                "{not-json",
                "[]",
                "{\"configName\":123}",
                "{\"configName\":\"c\",\"inputs\":\"bad\"}",
                "{\"configName\":\"c\",\"inputs\":[\"bad\"]}",
                "{\"configName\":\"c\",\"global\":[]}"
        };
        for (String badBody : badBodies) {
            CapturingClient client = new CapturingClient();
            client.setResponseBody(badBody);
            try {
                client.getLogtailPipelineConfig(PROJECT, CONFIG_NAME);
                fail("Expected LogException for body: " + badBody);
            } catch (LogException e) {
                assertEquals("test-request-id", e.GetRequestId());
                assertEquals(ErrorCodes.BAD_RESPONSE, e.GetErrorCode());
            }
        }
    }

    @Test
    public void testResponseDeserializeFromDirectly() throws Exception {
        ResponseMessage getMsg = new ResponseMessage();
        getMsg.addHeader(Consts.CONST_X_SLS_REQUESTID, "direct-get-req");
        getMsg.SetBody("{\"configName\":\"cfg-direct\",\"createTime\":12345}".getBytes(StandardCharsets.UTF_8));
        GetLogtailPipelineConfigResponse getResp = GetLogtailPipelineConfigResponse.deserializeFrom(getMsg);
        assertEquals("direct-get-req", getResp.GetRequestId());
        assertEquals("cfg-direct", getResp.getConfig().getConfigName());
        assertEquals(12345L, getResp.getConfig().getCreateTime());

        ResponseMessage listMsg = new ResponseMessage();
        listMsg.addHeader(Consts.CONST_X_SLS_REQUESTID, "direct-list-req");
        listMsg.SetBody("{\"count\":1,\"total\":3,\"configs\":[\"cfg-direct\"]}".getBytes(StandardCharsets.UTF_8));
        ListLogtailPipelineConfigResponse listResp = ListLogtailPipelineConfigResponse.deserializeFrom(listMsg);
        assertEquals("direct-list-req", listResp.GetRequestId());
        assertEquals(1, listResp.getCount());
        assertEquals(3, listResp.getTotal());
        assertEquals(Collections.singletonList("cfg-direct"), listResp.getConfigs());
    }

    @Test
    public void testDeleteRequestAndConvenienceOverload() throws Exception {
        CapturingClient client = new CapturingClient();

        DeleteLogtailPipelineConfigResponse response = client.deleteLogtailPipelineConfig(
                new DeleteLogtailPipelineConfigRequest(PROJECT, CONFIG_NAME));
        assertEquals("test-request-id", response.GetRequestId());
        assertEquals(HttpMethod.DELETE, client.method);
        assertEquals("/pipelineconfigs/" + CONFIG_NAME, client.resourceUri);

        DeleteLogtailPipelineConfigResponse convResponse = client.deleteLogtailPipelineConfig(PROJECT, CONFIG_NAME);
        assertEquals("test-request-id", convResponse.GetRequestId());
        assertEquals(HttpMethod.DELETE, client.method);
        assertEquals("/pipelineconfigs/" + CONFIG_NAME, client.resourceUri);
    }

    @Test
    public void testListVariantsAndParamClearing() throws Exception {
        CapturingClient client = new CapturingClient();
        client.setResponseBody("{\"count\":2,\"total\":5,\"configs\":[\"cfg-1\",\"cfg-2\"]}");

        // Basic overload -> no query params
        ListLogtailPipelineConfigResponse r1 = client.listLogtailPipelineConfig(PROJECT);
        assertEquals(HttpMethod.GET, client.method);
        assertEquals("/pipelineconfigs", client.resourceUri);
        assertTrue(client.parameters.isEmpty());
        assertEquals(2, r1.getCount());
        assertEquals(5, r1.getTotal());
        assertEquals(Arrays.asList("cfg-1", "cfg-2"), r1.getConfigs());

        // Pagination via request object
        ListLogtailPipelineConfigRequest pageReq = new ListLogtailPipelineConfigRequest(PROJECT, 10, 20);
        client.listLogtailPipelineConfig(pageReq);
        assertEquals(2, client.parameters.size());
        assertEquals("10", client.parameters.get("offset"));
        assertEquals("20", client.parameters.get("size"));

        // configName filter
        ListLogtailPipelineConfigRequest nameReq = new ListLogtailPipelineConfigRequest(PROJECT, "cfg-", 0, 50);
        client.listLogtailPipelineConfig(nameReq);
        assertEquals(3, client.parameters.size());
        assertEquals("cfg-", client.parameters.get("configName"));
        assertEquals("0", client.parameters.get("offset"));
        assertEquals("50", client.parameters.get("size"));

        // logstoreName-only filter (configName null or empty)
        ListLogtailPipelineConfigRequest logstoreReq = new ListLogtailPipelineConfigRequest(
                PROJECT, null, "test-logstore", 0, 100);
        client.listLogtailPipelineConfig(logstoreReq);
        assertFalse(client.parameters.containsKey("configName"));
        assertEquals("test-logstore", client.parameters.get("logstoreName"));
        assertEquals("0", client.parameters.get("offset"));
        assertEquals("100", client.parameters.get("size"));

        logstoreReq.setConfigName("");
        logstoreReq.setOffset(5);
        logstoreReq.setSize(10);
        client.listLogtailPipelineConfig(logstoreReq);
        assertFalse(client.parameters.containsKey("configName"));
        assertEquals("test-logstore", client.parameters.get("logstoreName"));
        assertEquals("5", client.parameters.get("offset"));
        assertEquals("10", client.parameters.get("size"));

        // Single Integer setter supports both int and null, clearing removes params cleanly
        ListLogtailPipelineConfigRequest req = new ListLogtailPipelineConfigRequest(
                PROJECT, "cfg-a", "store-a", 1, 20);
        assertEquals(4, req.GetAllParams().size());
        req.setConfigName(null);
        req.setLogstoreName("");
        req.setOffset(null);
        req.setSize(null);
        assertTrue(req.GetAllParams().isEmpty());

        // Absent configs field returns empty list
        client.setResponseBody("{\"count\":0,\"total\":0}");
        ListLogtailPipelineConfigResponse emptyConfigs = client.listLogtailPipelineConfig(req);
        assertEquals(0, emptyConfigs.getCount());
        assertEquals(0, emptyConfigs.getTotal());
        assertTrue(emptyConfigs.getConfigs().isEmpty());
    }

    @Test
    public void testListInvalidResponsesThrowBadResponse() {
        String[] badBodies = {
                null,
                "",
                "{invalid",
                "{\"count\":1,\"total\":1,\"configs\":\"not-an-array\"}",
                "{\"count\":1,\"total\":1,\"configs\":[null]}",
                "{\"count\":1,\"total\":1,\"configs\":[{}]}"
        };
        for (String badBody : badBodies) {
            CapturingClient client = new CapturingClient();
            client.setResponseBody(badBody);
            try {
                client.listLogtailPipelineConfig(PROJECT);
                fail("Expected LogException for body: " + badBody);
            } catch (LogException e) {
                assertEquals(ErrorCodes.BAD_RESPONSE, e.GetErrorCode());
                assertEquals("test-request-id", e.GetRequestId());
            }
        }
    }

    @Test
    public void testParameterValidation() throws Exception {
        final CapturingClient client = new CapturingClient();
        final LogtailPipelineConfig validConfig = buildFullConfig();

        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.createLogtailPipelineConfig(null);
            }
        });
        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.createLogtailPipelineConfig("", validConfig);
            }
        });
        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.createLogtailPipelineConfig(PROJECT, null);
            }
        });
        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.updateLogtailPipelineConfig(null);
            }
        });
        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.getLogtailPipelineConfig((GetLogtailPipelineConfigRequest) null);
            }
        });
        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.deleteLogtailPipelineConfig((DeleteLogtailPipelineConfigRequest) null);
            }
        });
        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.listLogtailPipelineConfig((ListLogtailPipelineConfigRequest) null);
            }
        });
        assertInvalidParameter(new CheckedRunnable() {
            @Override
            public void run() throws Exception {
                client.listLogtailPipelineConfig("");
            }
        });

        String[] invalidNames = {"", "a", "../bad", "bad/name"};
        for (final String invalidName : invalidNames) {
            assertInvalidParameter(new CheckedRunnable() {
                @Override
                public void run() throws Exception {
                    client.createLogtailPipelineConfig(PROJECT, new LogtailPipelineConfig(invalidName));
                }
            });
            assertInvalidParameter(new CheckedRunnable() {
                @Override
                public void run() throws Exception {
                    client.updateLogtailPipelineConfig(PROJECT, new LogtailPipelineConfig(invalidName));
                }
            });
            assertInvalidParameter(new CheckedRunnable() {
                @Override
                public void run() throws Exception {
                    client.getLogtailPipelineConfig(new GetLogtailPipelineConfigRequest(PROJECT, invalidName));
                }
            });
            assertInvalidParameter(new CheckedRunnable() {
                @Override
                public void run() throws Exception {
                    client.deleteLogtailPipelineConfig(new DeleteLogtailPipelineConfigRequest(PROJECT, invalidName));
                }
            });
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testDefensiveCopiesIsolateMutations() throws Exception {
        LogtailPipelineConfig original = buildFullConfig();
        CreateLogtailPipelineConfigRequest createReq = new CreateLogtailPipelineConfigRequest(PROJECT, original);
        UpdateLogtailPipelineConfigRequest updateReq = new UpdateLogtailPipelineConfigRequest(PROJECT, original);
        GetLogtailPipelineConfigResponse getResp = new GetLogtailPipelineConfigResponse(
                new HashMap<String, String>(), original);

        original.setLogSample("mutated");
        original.getGlobal().put("TopicType", "mutated");
        List<Object> filePaths = (List<Object>) original.getInputs().get(0).get("FilePaths");
        filePaths.add("/mutated.log");
        original.getInputs().get(0).put("Type", "mutated");

        assertEquals("sample log line", createReq.getConfig().getLogSample());
        assertEquals("filepath", createReq.getConfig().getGlobal().get("TopicType"));
        assertEquals("input_file", createReq.getConfig().getInputs().get(0).get("Type"));
        assertEquals(Collections.singletonList("/var/log/*.log"),
                createReq.getConfig().getInputs().get(0).get("FilePaths"));

        assertEquals("sample log line", updateReq.getConfig().getLogSample());
        assertEquals("filepath", updateReq.getConfig().getGlobal().get("TopicType"));
        assertEquals(Collections.singletonList("/var/log/*.log"),
                updateReq.getConfig().getInputs().get(0).get("FilePaths"));

        assertEquals("sample log line", getResp.getConfig().getLogSample());
        assertEquals("filepath", getResp.getConfig().getGlobal().get("TopicType"));
        assertEquals(Collections.singletonList("/var/log/*.log"),
                getResp.getConfig().getInputs().get(0).get("FilePaths"));

        // Reusing fromJsonString resets stale fields
        original.fromJsonString("{\"configName\":\"reset-only\"}");
        assertEquals("reset-only", original.getConfigName());
        assertNull(original.getLogSample());
        assertNull(original.getGlobal());
        assertNull(original.getInputs());
        assertNull(original.getProcessors());
        assertNull(original.getAggregators());
        assertNull(original.getFlushers());
        assertNull(original.getTask());
        assertEquals(0L, original.getCreateTime());
        assertEquals(0L, original.getLastModifyTime());
    }

    private static LogtailPipelineConfig buildFullConfig() {
        LogtailPipelineConfig config = new LogtailPipelineConfig(CONFIG_NAME);
        config.setLogSample("sample log line");

        Map<String, Object> global = new LinkedHashMap<String, Object>();
        global.put("TopicType", "filepath");
        config.setGlobal(global);

        Map<String, Object> input = new LinkedHashMap<String, Object>();
        input.put("Type", "input_file");
        input.put("FilePaths", new ArrayList<String>(Collections.singletonList("/var/log/*.log")));
        config.addInput(input);

        Map<String, Object> processor = new LinkedHashMap<String, Object>();
        processor.put("Type", "processor_parse_json_native");
        processor.put("SourceKey", "content");
        config.addProcessor(processor);

        Map<String, Object> aggregator = new LinkedHashMap<String, Object>();
        aggregator.put("Type", "aggregator_default");
        config.addAggregator(aggregator);

        Map<String, Object> flusher = new LinkedHashMap<String, Object>();
        flusher.put("Type", "flusher_sls");
        flusher.put("Logstore", "test-logstore");
        config.addFlusher(flusher);

        Map<String, Object> task = new LinkedHashMap<String, Object>();
        task.put("Type", "task_example");
        config.setTask(task);

        config.setCreateTime(1000L);
        config.setLastModifyTime(2000L);
        return config;
    }

    private static void assertInvalidParameter(CheckedRunnable runnable) throws Exception {
        try {
            runnable.run();
            fail("Expected InvalidParameter LogException");
        } catch (LogException e) {
            assertEquals(ErrorCodes.INVALID_PARAMETER, e.GetErrorCode());
        }
    }

    private interface CheckedRunnable {
        void run() throws Exception;
    }

    private static class CapturingClient extends Client {
        private String project;
        private HttpMethod method;
        private String resourceUri;
        private Map<String, String> parameters;
        private Map<String, String> headers;
        private byte[] body;
        private String responseBody = "";

        CapturingClient() {
            super("http://mock-sls.example.com", "access-id", "access-key");
        }

        void setResponseBody(String responseBody) {
            this.responseBody = responseBody;
        }

        @Override
        protected ResponseMessage SendData(String project, HttpMethod method, String resourceUri,
                                           Map<String, String> parameters, Map<String, String> headers,
                                           byte[] body) {
            this.project = project;
            this.method = method;
            this.resourceUri = resourceUri;
            this.parameters = new HashMap<String, String>(parameters);
            this.headers = new HashMap<String, String>(headers);
            this.body = body;

            ResponseMessage response = new ResponseMessage();
            response.setStatusCode(200);
            response.addHeader(Consts.CONST_X_SLS_REQUESTID, "test-request-id");
            if (responseBody != null) {
                response.SetBody(responseBody.getBytes(StandardCharsets.UTF_8));
            }
            return response;
        }
    }
}
