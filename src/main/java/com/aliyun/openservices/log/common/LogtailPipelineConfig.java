package com.aliyun.openservices.log.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.aliyun.openservices.log.exception.LogException;
import com.aliyun.openservices.log.internal.ErrorCodes;
import com.aliyun.openservices.log.util.Args;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Logtail pipeline configuration model.
 */
public class LogtailPipelineConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    private String configName;
    private String logSample;
    private Map<String, Object> global;
    private List<Map<String, Object>> inputs;
    private List<Map<String, Object>> processors;
    private List<Map<String, Object>> aggregators;
    private List<Map<String, Object>> flushers;
    private Map<String, Object> task;
    private long createTime = 0L;
    private long lastModifyTime = 0L;

    public LogtailPipelineConfig() {
    }

    public LogtailPipelineConfig(String configName) {
        this.configName = configName;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public String getLogSample() {
        return logSample;
    }

    public void setLogSample(String logSample) {
        this.logSample = logSample;
    }

    public Map<String, Object> getGlobal() {
        return global;
    }

    public void setGlobal(Map<String, Object> global) {
        this.global = global;
    }

    public List<Map<String, Object>> getInputs() {
        return inputs;
    }

    public void setInputs(List<Map<String, Object>> inputs) {
        this.inputs = inputs;
    }

    public void addInput(Map<String, Object> input) {
        Args.notNull(input, "input");
        if (this.inputs == null) {
            this.inputs = new ArrayList<Map<String, Object>>();
        }
        this.inputs.add(input);
    }

    public List<Map<String, Object>> getProcessors() {
        return processors;
    }

    public void setProcessors(List<Map<String, Object>> processors) {
        this.processors = processors;
    }

    public void addProcessor(Map<String, Object> processor) {
        Args.notNull(processor, "processor");
        if (this.processors == null) {
            this.processors = new ArrayList<Map<String, Object>>();
        }
        this.processors.add(processor);
    }

    public List<Map<String, Object>> getAggregators() {
        return aggregators;
    }

    public void setAggregators(List<Map<String, Object>> aggregators) {
        this.aggregators = aggregators;
    }

    public void addAggregator(Map<String, Object> aggregator) {
        Args.notNull(aggregator, "aggregator");
        if (this.aggregators == null) {
            this.aggregators = new ArrayList<Map<String, Object>>();
        }
        this.aggregators.add(aggregator);
    }

    public List<Map<String, Object>> getFlushers() {
        return flushers;
    }

    public void setFlushers(List<Map<String, Object>> flushers) {
        this.flushers = flushers;
    }

    public void addFlusher(Map<String, Object> flusher) {
        Args.notNull(flusher, "flusher");
        if (this.flushers == null) {
            this.flushers = new ArrayList<Map<String, Object>>();
        }
        this.flushers.add(flusher);
    }

    public Map<String, Object> getTask() {
        return task;
    }

    public void setTask(Map<String, Object> task) {
        this.task = task;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getLastModifyTime() {
        return lastModifyTime;
    }

    public void setLastModifyTime(long lastModifyTime) {
        this.lastModifyTime = lastModifyTime;
    }

    /**
     * Build the request JSON payload, omitting read-only timestamps and unset optional fields.
     *
     * @return request JSON object
     */
    public JSONObject toRequestJson() {
        JSONObject json = new JSONObject();
        if (configName != null) {
            json.put("configName", configName);
        }
        if (logSample != null) {
            json.put("logSample", logSample);
        }
        if (global != null) {
            json.put("global", global);
        }
        if (inputs != null) {
            json.put("inputs", inputs);
        }
        if (processors != null) {
            json.put("processors", processors);
        }
        if (aggregators != null) {
            json.put("aggregators", aggregators);
        }
        if (flushers != null) {
            json.put("flushers", flushers);
        }
        if (task != null) {
            json.put("task", task);
        }
        return json;
    }

    /**
     * Serialize the request payload to a JSON string without circular reference markers.
     *
     * @return JSON string for create/update requests
     */
    public String toRequestString() {
        return JSON.toJSONString(toRequestJson(), SerializerFeature.DisableCircularReferenceDetect);
    }

    /**
     * Build the full JSON object including {@code createTime} and {@code lastModifyTime}.
     *
     * @return full JSON object
     */
    public JSONObject toJsonObject() {
        JSONObject json = toRequestJson();
        json.put("createTime", createTime);
        json.put("lastModifyTime", lastModifyTime);
        return json;
    }

    /**
     * Serialize the full configuration to a JSON string without circular reference markers.
     *
     * @return full JSON string
     */
    public String toJsonString() {
        return JSON.toJSONString(toJsonObject(), SerializerFeature.DisableCircularReferenceDetect);
    }

    /**
     * Populate this instance from a JSON object, replacing all existing field values.
     *
     * @param dict parsed JSON object
     * @throws LogException if the JSON structure or field types are invalid
     */
    public void fromJsonObject(JSONObject dict) throws LogException {
        if (dict == null) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, "LogtailPipelineConfig json object is null", "");
        }
        try {
            this.configName = readJsonString(dict, "configName");
            this.logSample = readJsonString(dict, "logSample");
            this.global = readJsonMap(dict, "global");
            this.inputs = readJsonMapList(dict, "inputs");
            this.processors = readJsonMapList(dict, "processors");
            this.aggregators = readJsonMapList(dict, "aggregators");
            this.flushers = readJsonMapList(dict, "flushers");
            this.task = readJsonMap(dict, "task");
            this.createTime = dict.get("createTime") != null ? dict.getLongValue("createTime") : 0L;
            this.lastModifyTime = dict.get("lastModifyTime") != null ? dict.getLongValue("lastModifyTime") : 0L;
        } catch (JSONException | ClassCastException | NumberFormatException e) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, e.getMessage(), e, "");
        }
    }

    /**
     * Populate this instance from a JSON string with special key detection disabled.
     *
     * @param configString raw JSON string
     * @throws LogException if parsing fails or field types are invalid
     */
    public void fromJsonString(String configString) throws LogException {
        if (configString == null) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, "configString is null", "");
        }
        try {
            JSONObject dict = JSONObject.parseObject(configString, Feature.DisableSpecialKeyDetect);
            if (dict == null) {
                throw new LogException(ErrorCodes.BAD_RESPONSE, "The json string is empty or null", "");
            }
            fromJsonObject(dict);
        } catch (JSONException | ClassCastException e) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, e.getMessage(), e, "");
        }
    }

    private static String readJsonString(JSONObject dict, String key) throws LogException {
        if (!dict.containsKey(key) || dict.get(key) == null) {
            return null;
        }
        Object raw = dict.get(key);
        if (!(raw instanceof String)) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, "Field '" + key + "' must be a JSON string", "");
        }
        return (String) raw;
    }

    private static Map<String, Object> readJsonMap(JSONObject dict, String key) throws LogException {
        if (!dict.containsKey(key) || dict.get(key) == null) {
            return null;
        }
        Object raw = dict.get(key);
        if (!(raw instanceof JSONObject)) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, "Field '" + key + "' must be a JSON object", "");
        }
        return toJavaMap((JSONObject) raw);
    }

    private static List<Map<String, Object>> readJsonMapList(JSONObject dict, String key) throws LogException {
        if (!dict.containsKey(key) || dict.get(key) == null) {
            return null;
        }
        Object raw = dict.get(key);
        if (!(raw instanceof JSONArray)) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, "Field '" + key + "' must be a JSON array", "");
        }
        JSONArray array = (JSONArray) raw;
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>(array.size());
        for (Object item : array) {
            if (!(item instanceof JSONObject)) {
                throw new LogException(ErrorCodes.BAD_RESPONSE, "Each element in '" + key + "' must be a JSON object", "");
            }
            result.add(toJavaMap((JSONObject) item));
        }
        return result;
    }

    private static Map<String, Object> toJavaMap(JSONObject source) {
        Map<String, Object> map = new LinkedHashMap<String, Object>(source.size());
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            map.put(entry.getKey(), toJavaValue(entry.getValue()));
        }
        return map;
    }

    private static List<Object> toJavaList(JSONArray source) {
        List<Object> list = new ArrayList<Object>(source.size());
        for (Object item : source) {
            list.add(toJavaValue(item));
        }
        return list;
    }

    private static Object toJavaValue(Object value) {
        if (value instanceof JSONObject) {
            return toJavaMap((JSONObject) value);
        }
        if (value instanceof JSONArray) {
            return toJavaList((JSONArray) value);
        }
        return value;
    }
}
