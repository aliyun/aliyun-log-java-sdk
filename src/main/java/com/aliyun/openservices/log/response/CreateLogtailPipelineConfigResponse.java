package com.aliyun.openservices.log.response;

import java.util.Map;

/**
 * Response returned by the create Logtail pipeline configuration API.
 */
public class CreateLogtailPipelineConfigResponse extends Response {

    private static final long serialVersionUID = 1L;

    public CreateLogtailPipelineConfigResponse(Map<String, String> headers) {
        super(headers);
    }
}
