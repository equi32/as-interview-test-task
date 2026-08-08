package io.tempo.json.converter.dao;

import org.springframework.stereotype.Component;

@Component
public class GovernmentSourceDAO implements DataSourceDAO {

    private static final String DEFAULT = """
            {
              "results": [
                {
                  "employeeNumber": "W-2001",
                  "personal": { "fullName": "Grace Hopper" },
                  "work": { "emailAddress": "ghopper@navy.mil", "position": "Rear Admiral" },
                  "employmentStatus": "ACTIVE"
                },
                {
                  "employeeNumber": "W-2002",
                  "personal": { "fullName": "Katherine Johnson" },
                  "work": { "emailAddress": "kjohnson@navy.mil", "position": "Mathematician" },
                  "employmentStatus": "TERMINATED"
                }
              ]
            }
            """;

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
