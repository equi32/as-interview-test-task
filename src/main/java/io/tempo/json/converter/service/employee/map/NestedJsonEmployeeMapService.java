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
public class NestedJsonEmployeeMapService implements JsonEmployeeMapService {

    private static final Logger log = LoggerFactory.getLogger(NestedJsonEmployeeMapService.class);

    private static final String ACTIVE = "active";

    private final ObjectMapper objectMapper;

    @Autowired
    public NestedJsonEmployeeMapService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(JsonNode root) {
        return root.path("data").path("employees").isArray();
    }

    @Override
    public List<Employee> parseFromJson(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode employees = root.path("data").path("employees");

            if (!employees.isArray()) {
                log.warn("Employees JSON is not correct: {}", root);
                return Collections.emptyList();
            }

            return employees.valueStream()
                    .map(this::mapToEmployee)
                    .collect(Collectors.toList());
        } catch (Exception exception) {
            log.error("Failed to parse nested JSON payload", exception);
            return Collections.emptyList();
        }
    }

    private Employee mapToEmployee(JsonNode employeeNode) {
        return Employee.builder()
                .id(employeeNode.path("_id").asStringOpt().orElse(null))
                .fullName(getEmployeeFullName(employeeNode))
                .email(employeeNode.path("contact").path("workEmail").asStringOpt().orElse(null))
                .role(employeeNode.path("attributes").path("role").asStringOpt().orElse(null))
                .active(isActive(employeeNode))
                .build();
    }

    private String getEmployeeFullName(JsonNode employeeNode) {
        String first = getFirstName(employeeNode);
        String last = getLastName(employeeNode);
        if (first != null && last != null) {
            return String.format("%s %s", first, last);
        }
        if (first != null) {
            return first;
        }
        return last;
    }

    private String getFirstName(JsonNode employeeNode) {
        return employeeNode
                .path("profile")
                .path("name")
                .path("first")
                .asStringOpt()
                .orElse(null);
    }

    private String getLastName(JsonNode employeeNode) {
        return employeeNode
                .path("profile")
                .path("name")
                .path("last")
                .asStringOpt()
                .orElse(null);
    }

    private boolean isActive(JsonNode employeeNode) {
        return employeeNode
                .path("attributes")
                .path("status")
                .asStringOpt()
                .map(ACTIVE::equalsIgnoreCase)
                .orElse(false);
    }
}
