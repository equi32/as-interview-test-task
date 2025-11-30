package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Service
public class JsonEmployeeMapRouterService implements MapRouterService<Employee> {

    List result = new ArrayList<String>();

    @Autowired
    ArrayJsonEmployeeMapService arrayJsonEmployeeMapService;

    @Autowired
    NestedJsonEmployeeMapService nestedJsonEmployeeMapService;

    @Autowired
    DictionaryJsonEmployeeMapService dictionaryJsonEmployeeMapService;

    @Autowired
    ObjectMapper objectMapper;

    @Override
    public List map(String json) {
        if (objectMapper.readTree(json).isArray()) {
            result = arrayJsonEmployeeMapService.parseFromJson(json);
        } else if (objectMapper.readTree(json).path("users").isObject()) {
            result = dictionaryJsonEmployeeMapService.parseFromJson(json);
        } else if (objectMapper.readTree(json).path("data").path("employees").isArray()) {
            result = nestedJsonEmployeeMapService.parseFromJson(json);
        }
        return result;
    }
}
