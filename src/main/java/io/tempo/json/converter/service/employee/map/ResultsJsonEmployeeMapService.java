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
import java.util.stream.Collectors;

@Service
public class ResultsJsonEmployeeMapService implements JsonEmployeeMapService {

    private static final Logger log = LoggerFactory.getLogger(ResultsJsonEmployeeMapService.class);

    private static final String ACTIVE_STATUS = "ACTIVE";

    private final ObjectMapper objectMapper;

    @Autowired
    public ResultsJsonEmployeeMapService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(JsonNode root) {
        return root.path("results").isArray();
    }

    @Override
    public List<Employee> parseFromJson(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode results = root.path("results");

            if (!results.isArray()) {
                log.warn("Employees JSON is not correct: {}", root);
                return Collections.emptyList();
            }

            return results.valueStream()
                    .map(this::mapToEmployee)
                    .collect(Collectors.toList());
        } catch (Exception exception) {
            log.error("Failed to parse results JSON payload", exception);
            return Collections.emptyList();
        }
    }

    private Employee mapToEmployee(JsonNode employeeNode) {
        return Employee.builder()
                .id(employeeNode.path("employeeNumber").asStringOpt().orElse(null))
                .fullName(employeeNode.path("personal").path("fullName").asStringOpt().orElse(null))
                .email(employeeNode.path("work").path("emailAddress").asStringOpt().orElse(null))
                .role(employeeNode.path("work").path("position").asStringOpt().orElse(null))
                .active(isActive(employeeNode))
                .build();
    }

    private boolean isActive(JsonNode employeeNode) {
        return employeeNode.path("employmentStatus")
                .asStringOpt()
                .map(ACTIVE_STATUS::equalsIgnoreCase)
                .orElse(false);
    }
}
