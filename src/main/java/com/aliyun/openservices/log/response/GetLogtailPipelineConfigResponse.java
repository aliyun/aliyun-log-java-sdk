package com.aliyun.openservices.log.response;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.aliyun.openservices.log.common.LogtailPipelineConfig;
import com.aliyun.openservices.log.exception.LogException;
import com.aliyun.openservices.log.http.comm.ResponseMessage;
import com.aliyun.openservices.log.internal.ErrorCodes;

import java.util.Map;

/**
 * Response returned by the get Logtail pipeline configuration API.
 */
public class GetLogtailPipelineConfigResponse extends Response {

    private static final long serialVersionUID = 1L;

    private LogtailPipelineConfig config;

    public GetLogtailPipelineConfigResponse(Map<String, String> headers, LogtailPipelineConfig config) {
        super(headers);
        setConfig(config);
    }

    /**
     * Deserialize a {@link GetLogtailPipelineConfigResponse} from the HTTP response message.
     *
     * @param response HTTP response message
     * @return deserialized response
     * @throws LogException if the response body is empty, malformed, or contains invalid field types
     */
    public static GetLogtailPipelineConfigResponse deserializeFrom(ResponseMessage response) throws LogException {
        String requestId = response.getRequestId();
        byte[] rawBody = response.GetRawBody();
        String body = rawBody == null ? null : response.GetStringBody();
        if (body == null || body.isEmpty()) {
            throw new LogException(ErrorCodes.BAD_RESPONSE,
                    "The response is not valid logtail pipeline config json string : empty body", requestId);
        }
        try {
            JSONObject object = JSONObject.parseObject(body, Feature.DisableSpecialKeyDetect);
            if (object == null) {
                throw new LogException(ErrorCodes.BAD_RESPONSE,
                        "The response is not valid logtail pipeline config json string : " + body, requestId);
            }
            LogtailPipelineConfig config = new LogtailPipelineConfig();
            config.fromJsonObject(object);
            return new GetLogtailPipelineConfigResponse(response.getHeaders(), config);
        } catch (LogException e) {
            throw new LogException(ErrorCodes.BAD_RESPONSE, e.GetErrorMessage(), e.getCause(), requestId);
        } catch (JSONException | ClassCastException e) {
            throw new LogException(ErrorCodes.BAD_RESPONSE,
                    "The response is not valid json string : " + body, e, requestId);
        }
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
