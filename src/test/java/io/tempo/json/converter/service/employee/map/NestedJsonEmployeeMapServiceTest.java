package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class NestedJsonEmployeeMapServiceTest {

    private NestedJsonEmployeeMapService sut;

    @BeforeEach
    void setUp() {
        sut = new NestedJsonEmployeeMapService(new ObjectMapper());
    }

    @Test
    void parseFromJson_shouldReturnEmployeesByJson() throws IOException {
        String json = Files.readString(Path.of("src/test/resources/structure/nested.json"));
        Employee firstExpectedEmployee = Employee.builder()
                .id("e_554")
                .fullName("Sarah Connor")
                .email("s.connor@tech.io")
                .role("Chief Officer")
                .active(true)
                .build();
        Employee secondExpectedEmployee = Employee.builder()
                .id("e_555")
                .fullName("John Doe")
                .email("j.doe@tech.io")
                .role("Junior Dev")
                .active(false)
                .build();

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).containsExactlyInAnyOrder(firstExpectedEmployee, secondExpectedEmployee);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "{}", "["})
    void parseFromJson_shouldReturnEmptyList_whenJsonIsIncorrect() {
        String json = "{";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @Test
    void parseFromJson_shouldReturnEmptyList_whenJsonIsEmpty() {
        String json = "{\"data\": {\"employees\": []}}";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @Test
    void parseFromJson_shouldReturnEmptyList_whenEmployeesJsonNodeIsNotExists() {
        String json = "{\"data\": {}}";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(delimiterString = "|", value = {
            "{\"data\": {\"employees\": [{}]}} | NULL",
            "{\"data\": {\"employees\": [{\"profile\": {\"name\": {}}}]}} | NULL",
            "{\"data\": {\"employees\": [{\"profile\": {\"name\": {\"last\": \"Connor\"}}}]}} | Connor",
            "{\"data\": {\"employees\": [{\"profile\": {\"name\": {\"first\": \"Sarah\"}}}]}} | Sarah",
            "{\"data\": {\"employees\": [{\"profile\": {\"name\": {\"first\": \"Sarah\",\"last\": \"Connor\"}}}]}} | Sarah Connor"
    }, nullValues = "NULL")
    void parseFromJson_shouldReturnCorrectRole_whenJsonHaveNotCustomAttributes(String json, String expectedResult) {
        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isNotEmpty();
        assertThat(actualResult.getFirst().fullName()).isEqualTo(expectedResult);
    }
}