package io.tempo.json.converter.dao;

import org.springframework.stereotype.Component;

@Component
public class LegacySystemSourceDAO implements DataSourceDAO {

    private static final String DEFAULT = "[\n" +
            "  {\n" +
            "    \"user_id\": 101,\n" +
            "    \"first_name\": \"Alice\",\n" +
            "    \"last_name\": \"Smith\",\n" +
            "    \"contact_email\": \"alice@company.net\",\n" +
            "    \"job_title\": \"Senior Engineer\",\n" +
            "    \"is_active\": 1,\n" +
            "    \"joined_date\": \"2023-01-15\"\n" +
            "  },\n" +
            "  {\n" +
            "    \"user_id\": 102,\n" +
            "    \"first_name\": \"Bob\",\n" +
            "    \"last_name\": \"Jones\",\n" +
            "    \"contact_email\": \"bob@company.net\",\n" +
            "    \"job_title\": \"Designer\",\n" +
            "    \"is_active\": 0,\n" +
            "    \"joined_date\": \"2022-11-20\"\n" +
            "  }\n" +
            "]";

    private static String DATA = DEFAULT;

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
