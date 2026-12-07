package com.aliyun.openservices.log.common;

import java.util.ArrayList;
import java.util.List;

import com.aliyun.openservices.log.internal.json.JSONArray;
import com.aliyun.openservices.log.internal.json.JSONException;
import com.aliyun.openservices.log.internal.json.JSONObject;
import com.aliyun.openservices.log.exception.LogException;
import com.aliyun.openservices.log.annotation.InternalApi;

public class IndexLine implements JsonSerializable, JsonDeserializable {
	private List<String> token = new ArrayList<String>();
	private List<String> optionToken = new ArrayList<String>();
	private boolean caseSensitive;
	private boolean chn;
	private List<String> includeKeys = new ArrayList<String>();
	private List<String> excludeKeys = new ArrayList<String>();
	private boolean autoKeyDetect = false;
	private List<String> autoTextKeys = new ArrayList<String>();
	private Integer autoKeyCountLimit;

	public IndexLine() {

	}

	public IndexLine(List<String> token, boolean caseSensitive) {
		SetToken(token);
		this.caseSensitive = caseSensitive;
		this.chn = false;
	}

	public IndexLine(List<String> token, List<String> optionToken, boolean caseSensitive) {
		this(token, caseSensitive);
		this.optionToken = optionToken;
	}

	public IndexLine(IndexLine other) {
		SetToken(other.GetToken());
		SetOptionToken(other.GetOptionToken());
		this.caseSensitive = other.GetCaseSensitive();
		this.chn = other.GetChn();
		SetIncludeKeys(other.GetIncludeKeys());
		SetExcludeKeys(other.GetExcludeKeys());
		setAutoKeyDetect(other.isAutoKeyDetect());
		setAutoTextKeys(other.getAutoTextKeys());
		setAutoKeyCountLimit(other.getAutoKeyCountLimit());
	}

	/**
	 * @return the token
	 */
	public List<String> GetToken() {
		return token;
	}
	/**
	 * @return the optionToken
	 */
	public List<String> GetOptionToken() {
		return optionToken;
	}
	/**
	 * @return the caseSensitive
	 */
	public boolean GetCaseSensitive() {
		return caseSensitive;
	}
	/**
	 * @return chn
	 */
	public boolean GetChn() {
		return chn;
	}
	/**
	 * @param token the token to set
	 */
	public void SetToken(List<String> token) {
		this.token = new ArrayList<String>(token);
	}
	/**
	 * @param optionToken the option token to set
	 */
	public void SetOptionToken(List<String> optionToken) {
		this.optionToken = new ArrayList<String>(optionToken);
	}
	/**
	 * @param caseSensitive the caseSensitive to set
	 */
	public void SetCaseSensitive(boolean caseSensitive) {
		this.caseSensitive = caseSensitive;
	}
	/**
	 * @param chn to set
	 */
	public void SetChn(boolean chn) {
		this.chn = chn;
	}

	/**
	 * @return the includeKeys
	 */
	public List<String> GetIncludeKeys() {
		return includeKeys;
	}

	/**
	 * @return the excludeKeys
	 */
	public List<String> GetExcludeKeys() {
		return excludeKeys;
	}

	/**
	 * @param includeKeys the includeKeys to set
	 */
	public void SetIncludeKeys(List<String> includeKeys) {
		this.includeKeys = new ArrayList<String>(includeKeys);
	}

	/**
	 * @param excludeKeys the excludeKeys to set
	 */
	public void SetExcludeKeys(List<String> excludeKeys) {
		this.excludeKeys = new ArrayList<String>(excludeKeys);
	}

	public boolean isAutoKeyDetect() {
		return autoKeyDetect;
	}

	public void setAutoKeyDetect(boolean autoKeyDetect) {
		this.autoKeyDetect = autoKeyDetect;
	}

	/**
	 * @return automatically discovered text fields, empty by default
	 */
	public List<String> getAutoTextKeys() {
		return autoTextKeys;
	}

	/**
	 * Sets the complete list of keys treated as automatically discovered text field
	 * indexes. Statistical analysis is enabled for these field indexes. Tokenization
	 * and case sensitivity inherit the full-text (line) index settings.
	 * Disabling auto key detection stops discovery of new fields; existing
	 * autoTextKeys remain effective and are retained unless explicitly cleared.
	 * Updates replace this list, so preserve existing fields when changing other
	 * index settings.
	 *
	 * @param autoTextKeys fields to retain; null is treated as an empty list
	 */
	public void setAutoTextKeys(List<String> autoTextKeys) {
		this.autoTextKeys = autoTextKeys == null ? new ArrayList<String>() : new ArrayList<String>(autoTextKeys);
	}

	public Integer getAutoKeyCountLimit() {
		return autoKeyCountLimit;
	}

	public void setAutoKeyCountLimit(Integer autoKeyCountLimit) {
		this.autoKeyCountLimit = autoKeyCountLimit;
	}

	@InternalApi
	public JSONObject toRequestJson() {
		JSONObject line = new JSONObject();
		JSONArray tokenDict = new JSONArray();
		for (String item : token) {
			tokenDict.add(item);
		}
		line.put("token", tokenDict);

		if (!optionToken.isEmpty()) {
			JSONArray optionTokenDict = new JSONArray();
			for (String item : optionToken) {
				optionTokenDict.add(item);
			}
			line.put("option_token", optionTokenDict);
		}

		if (includeKeys.size() > 0) {
			JSONArray includeKeysDict = new JSONArray();
			for (String item : includeKeys) {
				includeKeysDict.add(item);
			}
			line.put("include_keys", includeKeysDict);
		}

		if (excludeKeys.size() > 0) {
			JSONArray excludeKeysDict = new JSONArray();
			for (String item : excludeKeys) {
				excludeKeysDict.add(item);
			}
			line.put("exclude_keys", excludeKeysDict);
		}

		line.put("caseSensitive", GetCaseSensitive());
		line.put("chn", GetChn());
		line.put("auto_key_detect", isAutoKeyDetect());
		JSONArray autoTextKeysDict = new JSONArray();
		for (String item : autoTextKeys) {
			autoTextKeysDict.add(item);
		}
		line.put("auto_text_keys", autoTextKeysDict);
		if (autoKeyCountLimit != null) {
			line.put("auto_key_count_limit", autoKeyCountLimit);
		}
		return line;
	}

	public String toRequestString() {
		return toRequestJson().toString();
	}

	@InternalApi
	public JSONObject toJsonObject() {
		return toRequestJson();
	}


	@InternalApi
	public void fromJsonObject(JSONObject dict) throws LogException {
		try {
			if (dict.containsKey("caseSensitive")) {
				SetCaseSensitive(dict.getBoolean("caseSensitive"));
			} else {
				SetCaseSensitive(false);
			}
			if (dict.containsKey("chn")) {
				SetChn(dict.getBooleanValue("chn"));
			} else {
				SetChn(false);
			}

			JSONArray tokenDict = dict.getJSONArray("token");
			token = new ArrayList<String>();
			for (int i = 0;i < tokenDict.size();i++) {
				token.add(tokenDict.getString(i));
			}

			if (dict.containsKey("include_keys")) {
				JSONArray includeKeysDict = dict.getJSONArray("include_keys");
				includeKeys = new ArrayList<String>();
				for (int i = 0;i < includeKeysDict.size();i++) {
					includeKeys.add(includeKeysDict.getString(i));
				}
			}

			if (dict.containsKey("exclude_keys")) {
				JSONArray excludeKeysDict = dict.getJSONArray("exclude_keys");
				excludeKeys = new ArrayList<String>();
				for (int i = 0;i < excludeKeysDict.size();i++) {
					excludeKeys.add(excludeKeysDict.getString(i));
				}
			}
			autoKeyDetect = dict.getBooleanValue("auto_key_detect");
			autoTextKeys = new ArrayList<String>();
			JSONArray autoTextKeysDict = dict.getJSONArray("auto_text_keys");
			if (autoTextKeysDict != null) {
				for (int i = 0; i < autoTextKeysDict.size(); i++) {
					autoTextKeys.add(autoTextKeysDict.getString(i));
				}
			}
			if (dict.containsKey("auto_key_count_limit")) {
				autoKeyCountLimit = dict.getIntValue("auto_key_count_limit");
			}
		} catch (JSONException e) {
			throw new LogException("FailToGenerateIndexLine", e.getMessage(), e, "");
		}
	}

	public void fromJsonString(String indexLineString) throws LogException {
		try {
			JSONObject dict = JSONObject.parseObject(indexLineString);
			fromJsonObject(dict);
		} catch (JSONException e) {
			throw new LogException("FailToGenerateIndexLine", e.getMessage(), e, "");
		}
	}

}
