package io.tempo.json.converter.dao;

import org.springframework.stereotype.Component;

@Component
public class SecuritySourceDAO implements DataSourceDAO {

    private static final String DEFAULT = "{\n" +
            "  \"data\": {\n" +
            "    \"employees\": [\n" +
            "      {\n" +
            "        \"_id\": \"e_554\",\n" +
            "        \"profile\": {\n" +
            "          \"name\": {\n" +
            "            \"first\": \"Sarah\",\n" +
            "            \"last\": \"Connor\"\n" +
            "          },\n" +
            "          \"age\": 34\n" +
            "        },\n" +
            "        \"contact\": {\n" +
            "          \"workEmail\": \"s.connor@tech.io\",\n" +
            "          \"phone\": \"555-0199\"\n" +
            "        },\n" +
            "        \"attributes\": {\n" +
            "          \"department\": \"Security\",\n" +
            "          \"role\": \"Chief Officer\",\n" +
            "          \"status\": \"active\"\n" +
            "        }\n" +
            "      },\n" +
            "      {\n" +
            "        \"_id\": \"e_555\",\n" +
            "        \"profile\": {\n" +
            "          \"name\": {\n" +
            "            \"first\": \"John\",\n" +
            "            \"last\": \"Doe\"\n" +
            "          },\n" +
            "          \"age\": 29\n" +
            "        },\n" +
            "        \"contact\": {\n" +
            "          \"workEmail\": \"j.doe@tech.io\",\n" +
            "          \"phone\": \"555-0200\"\n" +
            "        },\n" +
            "        \"attributes\": {\n" +
            "          \"department\": \"Engineering\",\n" +
            "          \"role\": \"Junior Dev\",\n" +
            "          \"status\": \"on_leave\"\n" +
            "        }\n" +
            "      }\n" +
            "    ]\n" +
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
