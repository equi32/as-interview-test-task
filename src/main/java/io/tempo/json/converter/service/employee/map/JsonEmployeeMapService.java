package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;

import java.util.List;

public interface JsonEmployeeMapService {

    List<Employee> parseFromJson(String json);
}
