package com.aliyun.openservices.log.response;

import java.util.Map;

/**
 * Response returned by the update Logtail pipeline configuration API.
 */
public class UpdateLogtailPipelineConfigResponse extends Response {

    private static final long serialVersionUID = 1L;

    public UpdateLogtailPipelineConfigResponse(Map<String, String> headers) {
        super(headers);
    }
}
