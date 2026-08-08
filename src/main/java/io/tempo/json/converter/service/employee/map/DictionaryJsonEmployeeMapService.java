package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DictionaryJsonEmployeeMapService implements JsonEmployeeMapService {

    private static final Logger log = LoggerFactory.getLogger(DictionaryJsonEmployeeMapService.class);

    private final ObjectMapper objectMapper;

    @Autowired
    public DictionaryJsonEmployeeMapService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(JsonNode root) {
        return root.path("users").isObject();
    }

    @Override
    public List<Employee> parseFromJson(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode usersMap = root.path("users");

            if (usersMap.isEmpty()) {
                log.warn("Employees JSON is not correct: {}", root);
                return Collections.emptyList();
            }

            return usersMap.propertyStream()
                    .map(this::mapToEmployee)
                    .collect(Collectors.toList());
        } catch (Exception exception) {
            log.error("Failed to parse dictionary JSON payload", exception);
            return Collections.emptyList();
        }
    }

    private Employee mapToEmployee(Map.Entry<String, JsonNode> employeeEntry) {
        JsonNode employeeNode = employeeEntry.getValue();
        return Employee.builder()
                .id(employeeEntry.getKey())
                .fullName(employeeNode.path("displayName").asStringOpt().orElse(null))
                .email(employeeNode.path("mainEmail").asStringOpt().orElse(null))
                .role(getEmployeeRole(employeeNode))
                .active(!employeeNode
                        .path("metadata")
                        .path("account_suspended")
                        .asBooleanOpt()
                        .orElse(true))
                .build();
    }

    private String getEmployeeRole(JsonNode employeeNode) {
        JsonNode attributes = employeeNode.path("metadata").path("custom_attributes");

        if (!attributes.isArray()) {
            return null;
        }

        for (JsonNode attr : attributes) {
            if ("role".equals(attr.path("key").asStringOpt().orElse(""))) {
                return attr.path("value").asStringOpt().orElse(null);
            }
        }

        return null;
    }
}
