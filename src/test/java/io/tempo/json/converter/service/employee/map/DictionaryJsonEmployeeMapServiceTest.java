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
class DictionaryJsonEmployeeMapServiceTest {

    private DictionaryJsonEmployeeMapService sut;

    @BeforeEach
    void setUp() {
        sut = new DictionaryJsonEmployeeMapService(new ObjectMapper());
    }

    @Test
    void parseFromJson_shouldReturnEmployeesByJson() throws IOException {
        String json = Files.readString(Path.of("src/test/resources/structure/dictionary.json"));
        Employee firstExpectedEmployee = Employee.builder()
                .id("U-8899")
                .fullName("Michael Scott")
                .email("mscott@paper.biz")
                .role("Manager")
                .active(true)
                .build();
        Employee secondExpectedEmployee = Employee.builder()
                .id("U-9900")
                .fullName("Pam Beesly")
                .email("pam@paper.biz")
                .role("Admin")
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
        String json = "{\"users\": {}}";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(delimiterString = "|", value = {
            "{\"users\":{\"U-8899\":{\"metadata\": {}}}} | NULL",
            "{\"users\":{\"U-8899\":{\"metadata\": {\"custom_attributes\": []}}}} | NULL",
            "{\"users\":{\"U-8899\":{\"metadata\": {\"custom_attributes\": [{\"value\": \"Admin\"}]}}}} | NULL",
            "{\"users\":{\"U-8899\":{\"metadata\": {\"custom_attributes\": [{\"key\": \"role\"}]}}}} | NULL",
            "{\"users\":{\"U-8899\":{\"metadata\": {\"custom_attributes\": [{ \"key\": \"role\", \"value\": \"Admin\" }]}}}} | Admin"
    }, nullValues = "NULL")
    void parseFromJson_shouldReturnCorrectRole_whenJsonHaveNotCustomAttributes(String json, String expectedResult) {
        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isNotEmpty();
        assertThat(actualResult.getFirst().role()).isEqualTo(expectedResult);
    }
}