package com.aliyun.openservices.log.response;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.aliyun.openservices.log.exception.LogException;
import com.aliyun.openservices.log.http.comm.ResponseMessage;
import com.aliyun.openservices.log.internal.ErrorCodes;
import com.aliyun.openservices.log.util.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Response returned by the list Logtail pipeline configuration API.
 */
public class ListLogtailPipelineConfigResponse extends Response {

    private static final long serialVersionUID = 1L;

    private int count;
    private int total;
    private List<String> configs;

    public ListLogtailPipelineConfigResponse(Map<String, String> headers, int count, int total, List<String> configs) {
        super(headers);
        this.count = count;
        this.total = total;
        this.configs = configs == null ? new ArrayList<String>() : new ArrayList<String>(configs);
    }

    /**
     * Deserialize a {@link ListLogtailPipelineConfigResponse} from the HTTP response message.
     *
     * @param response HTTP response message
     * @return deserialized response
     * @throws LogException if the response body is empty, malformed, or contains invalid field types
     */
    public static ListLogtailPipelineConfigResponse deserializeFrom(ResponseMessage response) throws LogException {
        String requestId = response.getRequestId();
        byte[] rawBody = response.GetRawBody();
        String body = rawBody == null ? null : response.GetStringBody();
        if (body == null || body.isEmpty()) {
            throw new LogException(ErrorCodes.BAD_RESPONSE,
                    "The response is not valid list logtail pipeline config json string : empty body", requestId);
        }
        try {
            JSONObject object = JSONObject.parseObject(body, Feature.DisableSpecialKeyDetect);
            if (object == null) {
                throw new LogException(ErrorCodes.BAD_RESPONSE,
                        "The response is not valid list logtail pipeline config json string : " + body, requestId);
            }
            int total = object.getIntValue("total");
            int count = object.getIntValue("count");
            List<String> configs = new ArrayList<String>();
            if (object.containsKey("configs") && object.get("configs") != null) {
                Object rawConfigs = object.get("configs");
                if (!(rawConfigs instanceof JSONArray)) {
                    throw new LogException(ErrorCodes.BAD_RESPONSE,
                            "The response is not valid logtail pipeline config json array string : "
                                    + Utils.safeToString(rawConfigs), requestId);
                }
                JSONArray array = (JSONArray) rawConfigs;
                for (int i = 0; i < array.size(); i++) {
                    Object item = array.get(i);
                    if (!(item instanceof String)) {
                        throw new LogException(ErrorCodes.BAD_RESPONSE,
                                "Each element in 'configs' must be a JSON string : " + Utils.safeToString(item),
                                requestId);
                    }
                    configs.add((String) item);
                }
            }
            return new ListLogtailPipelineConfigResponse(response.getHeaders(), count, total, configs);
        } catch (JSONException | ClassCastException | NumberFormatException e) {
            throw new LogException(ErrorCodes.BAD_RESPONSE,
                    "The response is not valid list logtail pipeline config json string : " + body, e, requestId);
        }
    }

    public int getCount() {
        return count;
    }

    public int getTotal() {
        return total;
    }

    public List<String> getConfigs() {
        return configs;
    }
}
