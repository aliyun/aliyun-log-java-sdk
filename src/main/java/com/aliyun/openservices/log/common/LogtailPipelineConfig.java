package com.aliyun.openservices.log.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.alibaba.fastjson.serializer.SerializerFeature;

import java.io.Serializable;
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

    @JSONField(serialize = false)
    private long createTime;

    @JSONField(serialize = false)
    private long lastModifyTime;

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

    public List<Map<String, Object>> getProcessors() {
        return processors;
    }

    public void setProcessors(List<Map<String, Object>> processors) {
        this.processors = processors;
    }

    public List<Map<String, Object>> getAggregators() {
        return aggregators;
    }

    public void setAggregators(List<Map<String, Object>> aggregators) {
        this.aggregators = aggregators;
    }

    public List<Map<String, Object>> getFlushers() {
        return flushers;
    }

    public void setFlushers(List<Map<String, Object>> flushers) {
        this.flushers = flushers;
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
     * Serialize the request payload to a JSON string without circular reference markers.
     *
     * @return JSON string for create/update requests
     */
    public String toRequestString() {
        return JSON.toJSONString(this, SerializerFeature.DisableCircularReferenceDetect);
    }
}
