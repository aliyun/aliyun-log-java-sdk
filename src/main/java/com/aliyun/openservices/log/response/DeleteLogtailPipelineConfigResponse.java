package com.aliyun.openservices.log.response;

import java.util.Map;

/**
 * Response returned by the delete Logtail pipeline configuration API.
 */
public class DeleteLogtailPipelineConfigResponse extends Response {

    private static final long serialVersionUID = 1L;

    public DeleteLogtailPipelineConfigResponse(Map<String, String> headers) {
        super(headers);
    }
}
