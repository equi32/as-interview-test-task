package io.tempo.json.converter.dao;

import org.springframework.stereotype.Component;

@Component
public class EngineeringSourceDAO implements DataSourceDAO {

    private static final String DEFAULT = "{\n" +
            "  \"users\": {\n" +
            "    \"U-8899\": {\n" +
            "      \"displayName\": \"Michael Scott\",\n" +
            "      \"mainEmail\": \"mscott@paper.biz\",\n" +
            "      \"metadata\": {\n" +
            "        \"custom_attributes\": [\n" +
            "          { \"key\": \"role\", \"value\": \"Senior Java Developer\" },\n" +
            "          { \"key\": \"location\", \"value\": \"Scranton\" }\n" +
            "        ],\n" +
            "        \"account_suspended\": false\n" +
            "      }\n" +
            "    },\n" +
            "    \"U-9900\": {\n" +
            "      \"displayName\": \"Pam Beesly\",\n" +
            "      \"mainEmail\": \"pam@paper.biz\",\n" +
            "      \"metadata\": {\n" +
            "        \"custom_attributes\": [\n" +
            "          { \"key\": \"role\", \"value\": \"Scala Engineer\" },\n" +
            "          { \"key\": \"location\", \"value\": \"Scranton\" }\n" +
            "        ],\n" +
            "        \"account_suspended\": true\n" +
            "      }\n" +
            "    }\n" +
            "  }\n" +
            "}";

    private String data = DEFAULT;

    @Override
    public void reset() {
        data = DEFAULT;
    }

    @Override
    public void setData(String json) {
        data = json;
    }

    @Override
    public String getData() {
        return data;
    }
}
