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

@Service
public class JsonEmployeeMapRouterService implements MapRouterService<Employee> {

    private static final Logger log = LoggerFactory.getLogger(JsonEmployeeMapRouterService.class);

    private final List<JsonEmployeeMapService> mapServices;
    private final ObjectMapper objectMapper;

    @Autowired
    public JsonEmployeeMapRouterService(List<JsonEmployeeMapService> mapServices, ObjectMapper objectMapper) {
        this.mapServices = mapServices;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Employee> map(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            return mapServices.stream()
                    .filter(service -> service.supports(root))
                    .findFirst()
                    .map(service -> service.parseFromJson(json))
                    .orElseGet(() -> {
                        log.warn("No mapper supports this JSON payload shape");
                        return Collections.emptyList();
                    });
        } catch (Exception exception) {
            log.error("Failed to parse JSON payload", exception);
            return Collections.emptyList();
        }
    }
}
