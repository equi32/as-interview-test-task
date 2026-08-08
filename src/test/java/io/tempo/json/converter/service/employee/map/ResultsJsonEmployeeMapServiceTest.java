package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ResultsJsonEmployeeMapServiceTest {

    private ResultsJsonEmployeeMapService sut;

    @BeforeEach
    void setUp() {
        sut = new ResultsJsonEmployeeMapService(new ObjectMapper());
    }

    @Test
    void parseFromJson_shouldReturnEmployeesByJson() throws IOException {
        String json = Files.readString(Path.of("src/test/resources/structure/results.json"));
        Employee firstExpectedEmployee = Employee.builder()
                .id("W-2001")
                .fullName("Grace Hopper")
                .email("ghopper@navy.mil")
                .role("Rear Admiral")
                .active(true)
                .build();
        Employee secondExpectedEmployee = Employee.builder()
                .id("W-2002")
                .fullName("Katherine Johnson")
                .email("kjohnson@navy.mil")
                .role("Mathematician")
                .active(false)
                .build();

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).containsExactlyInAnyOrder(firstExpectedEmployee, secondExpectedEmployee);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "{}", "["})
    void parseFromJson_shouldReturnEmptyList_whenJsonIsIncorrect(String json) {
        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @Test
    void parseFromJson_shouldReturnEmptyList_whenResultsIsEmpty() {
        String json = "{\"results\": []}";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @Test
    void parseFromJson_shouldReturnEmptyList_whenResultsJsonNodeIsNotExists() {
        String json = "{}";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @Test
    void supports_shouldReturnTrue_whenResultsArrayPresent() {
        ObjectMapper objectMapper = new ObjectMapper();

        boolean actualResult = sut.supports(objectMapper.readTree("{\"results\": []}"));

        assertThat(actualResult).isTrue();
    }

    @Test
    void supports_shouldReturnFalse_whenResultsArrayMissing() {
        ObjectMapper objectMapper = new ObjectMapper();

        boolean actualResult = sut.supports(objectMapper.readTree("{}"));

        assertThat(actualResult).isFalse();
    }
}
