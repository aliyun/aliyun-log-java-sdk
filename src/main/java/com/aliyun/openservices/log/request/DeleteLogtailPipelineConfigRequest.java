package com.aliyun.openservices.log.request;

/**
 * The request used to delete a Logtail pipeline configuration.
 */
public class DeleteLogtailPipelineConfigRequest extends Request {

    private static final long serialVersionUID = 1L;

    private String configName;

    /**
     * Construct a request to delete a Logtail pipeline configuration.
     *
     * @param project    project name
     * @param configName Logtail pipeline configuration name
     */
    public DeleteLogtailPipelineConfigRequest(String project, String configName) {
        super(project);
        this.configName = configName;
    }

    /**
     * Get the Logtail pipeline configuration name.
     *
     * @return Logtail pipeline configuration name
     */
    public String getConfigName() {
        return configName;
    }

    /**
     * Set the Logtail pipeline configuration name.
     *
     * @param configName Logtail pipeline configuration name
     */
    public void setConfigName(String configName) {
        this.configName = configName;
    }
}
