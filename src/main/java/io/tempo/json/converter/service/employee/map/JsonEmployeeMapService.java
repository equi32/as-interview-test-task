package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;
import tools.jackson.databind.JsonNode;

import java.util.List;

public interface JsonEmployeeMapService {

    boolean supports(JsonNode root);

    List<Employee> parseFromJson(String json);
}
