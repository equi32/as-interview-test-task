package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.ArrayEmployeeDTO;
import io.tempo.json.converter.dto.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArrayJsonEmployeeMapService implements JsonEmployeeMapService {

    private static final TypeReference<List<ArrayEmployeeDTO>> ARRAY_TYPE_REFERENCE = new TypeReference<>(){};

    private final ObjectMapper objectMapper;

    @Autowired
    public ArrayJsonEmployeeMapService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Employee> parseFromJson(String json) {
        try {
            return objectMapper.readValue(json, ARRAY_TYPE_REFERENCE)
                    .stream()
                    .map(this::mapToEmployee)
                    .collect(Collectors.toList());
        } catch (Exception exception) {
            System.err.println(exception.getMessage());
            return Collections.emptyList();
        }
    }

    private Employee mapToEmployee(ArrayEmployeeDTO arrayEmployeeDTO) {
        return Employee.builder()
                .id(String.valueOf(arrayEmployeeDTO.getUserId()))
                .fullName(getFullEmployeeName(arrayEmployeeDTO))
                .email(arrayEmployeeDTO.getEmail())
                .role(arrayEmployeeDTO.getJobTitle())
                .active(arrayEmployeeDTO.getIsActive() == 1)
                .build();
    }

    private String getFullEmployeeName(ArrayEmployeeDTO arrayEmployeeDTO) {
        if (arrayEmployeeDTO.getFirstName() != null &&  arrayEmployeeDTO.getLastName() != null) {
            return String.format("%s %s", arrayEmployeeDTO.getFirstName(), arrayEmployeeDTO.getLastName());
        }
        if (arrayEmployeeDTO.getFirstName() != null) {
            return arrayEmployeeDTO.getFirstName();
        }
        if (arrayEmployeeDTO.getLastName() != null) {
            return arrayEmployeeDTO.getLastName();
        }
        return null;
    }
}
