package io.tempo.json.converter.dao;

import org.springframework.stereotype.Component;

@Component
public class DesignSourceDAO implements DataSourceDAO {

    private static final String DEFAULT = "{\n" +
            "  \"users\": {\n" +
            "    \"U-9914\": {\n" +
            "      \"displayName\": \"Alex Montana\",\n" +
            "      \"mainEmail\": \"amontana@paper.biz\",\n" +
            "      \"metadata\": {\n" +
            "        \"custom_attributes\": [\n" +
            "          { \"key\": \"role\", \"value\": \"Designer\" },\n" +
            "          { \"key\": \"location\", \"value\": \"New-York\" }\n" +
            "        ],\n" +
            "        \"account_suspended\": false\n" +
            "      }\n" +
            "    },\n" +
            "    \"U-9999\": {\n" +
            "      \"displayName\": \"Mary McLaren\",\n" +
            "      \"mainEmail\": \"mmclaren@paper.biz\",\n" +
            "      \"metadata\": {\n" +
            "        \"custom_attributes\": [\n" +
            "          { \"key\": \"role\", \"value\": \"UX Designer\" },\n" +
            "          { \"key\": \"location\", \"value\": \"London\" }\n" +
            "        ],\n" +
            "        \"account_suspended\": true\n" +
            "      }\n" +
            "    }\n" +
            "  }\n" +
            "}";

    private static String DATA;

    @Override
    public void reset() {
        DATA = DEFAULT;
    }

    @Override
    public void setData(String json) {
        DATA = json;
    }

    @Override
    public String getData() {
        return DATA;
    }
}
