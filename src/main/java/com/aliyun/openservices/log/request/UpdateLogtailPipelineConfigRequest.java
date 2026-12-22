package com.aliyun.openservices.log.request;

import com.aliyun.openservices.log.common.LogtailPipelineConfig;

/**
 * The request used to update a Logtail pipeline configuration.
 */
public class UpdateLogtailPipelineConfigRequest extends Request {

    private static final long serialVersionUID = 1L;

    private LogtailPipelineConfig config;

    /**
     * Construct a request to update a Logtail pipeline configuration.
     *
     * @param project project name
     * @param config  Logtail pipeline configuration
     */
    public UpdateLogtailPipelineConfigRequest(String project, LogtailPipelineConfig config) {
        super(project);
        setConfig(config);
    }

    /**
     * Get the Logtail pipeline configuration.
     *
     * @return Logtail pipeline configuration
     */
    public LogtailPipelineConfig getConfig() {
        return config;
    }

    /**
     * Set the Logtail pipeline configuration using a defensive copy when non-null.
     *
     * @param config Logtail pipeline configuration
     */
    public void setConfig(LogtailPipelineConfig config) {
        this.config = config == null ? null : new LogtailPipelineConfig(config);
    }
}
