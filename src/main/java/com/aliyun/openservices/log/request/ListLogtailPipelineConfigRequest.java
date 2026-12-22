package com.aliyun.openservices.log.request;

import com.aliyun.openservices.log.common.Consts;

import java.util.HashMap;
import java.util.Map;

/**
 * The request used to list Logtail pipeline configurations.
 */
public class ListLogtailPipelineConfigRequest extends Request {

    private static final long serialVersionUID = 1L;

    private String configName;
    private String logstoreName;
    private Integer offset;
    private Integer size;

    /**
     * Construct a request to list Logtail pipeline configurations in a project.
     *
     * @param project project name
     */
    public ListLogtailPipelineConfigRequest(String project) {
        super(project);
    }

    /**
     * Construct a request to list Logtail pipeline configurations with pagination.
     *
     * @param project project name
     * @param offset  starting row offset
     * @param size    maximum number of configurations to return
     */
    public ListLogtailPipelineConfigRequest(String project, int offset, int size) {
        super(project);
        this.offset = offset;
        this.size = size;
    }

    /**
     * Construct a request to list Logtail pipeline configurations filtered by config name.
     *
     * @param project    project name
     * @param configName optional pipeline configuration name filter
     * @param offset     starting row offset
     * @param size       maximum number of configurations to return
     */
    public ListLogtailPipelineConfigRequest(String project, String configName, int offset, int size) {
        super(project);
        this.configName = configName;
        this.offset = offset;
        this.size = size;
    }

    /**
     * Construct a request to list Logtail pipeline configurations filtered by config name and logstore name.
     *
     * @param project      project name
     * @param configName   optional pipeline configuration name filter
     * @param logstoreName optional logstore name filter
     * @param offset       starting row offset
     * @param size         maximum number of configurations to return
     */
    public ListLogtailPipelineConfigRequest(String project, String configName, String logstoreName,
                                            int offset, int size) {
        super(project);
        this.configName = configName;
        this.logstoreName = logstoreName;
        this.offset = offset;
        this.size = size;
    }

    public String getConfigName() {
        return configName;
    }

    public void setConfigName(String configName) {
        this.configName = configName;
    }

    public String getLogstoreName() {
        return logstoreName;
    }

    public void setLogstoreName(String logstoreName) {
        this.logstoreName = logstoreName;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    @Override
    public Map<String, String> GetAllParams() {
        Map<String, String> params = new HashMap<String, String>(super.GetAllParams());
        if (configName != null && !configName.isEmpty()) {
            params.put(Consts.CONST_CONFIGNAME, configName);
        }
        if (logstoreName != null && !logstoreName.isEmpty()) {
            params.put(Consts.CONST_LOGSTORE_NAME, logstoreName);
        }
        if (offset != null) {
            params.put(Consts.CONST_OFFSET, String.valueOf(offset));
        }
        if (size != null) {
            params.put(Consts.CONST_SIZE, String.valueOf(size));
        }
        return params;
    }
}
