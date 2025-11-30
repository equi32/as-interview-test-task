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
class ArrayJsonEmployeeMapServiceTest {

    private ArrayJsonEmployeeMapService sut;

    @BeforeEach
    void setUp() {
        sut = new ArrayJsonEmployeeMapService(new ObjectMapper());
    }

    @Test
    void parseFromJson_shouldReturnEmployeesByJson() throws IOException {
        String json = Files.readString(Path.of("src/test/resources/structure/array.json"));
        Employee firstExpectedEmployee = Employee.builder()
                .id("101")
                .fullName("Alice Smith")
                .email("alice@company.net")
                .role("Senior Engineer")
                .active(true)
                .build();
        Employee secondExpectedEmployee = Employee.builder()
                .id("102")
                .fullName("Bob Jones")
                .email("bob@company.net")
                .role("Designer")
                .active(false)
                .build();

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).containsExactlyInAnyOrder(firstExpectedEmployee, secondExpectedEmployee);
    }

    @Test
    void parseFromJson_shouldReturnEmployeesByJson_whenFieldsIsNull() {
        String json = """
                [
                  {
                    "user_id": 0,
                    "first_name": null,
                    "last_name": null,
                    "contact_email": null,
                    "job_title": null,
                    "is_active": 0,
                    "joined_date": null
                  }
                ]
                """;
        Employee expectedEmployee = Employee.builder()
                .id("0")
                .active(false)
                .build();

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).containsExactly(expectedEmployee);
    }

    @ParameterizedTest
    @CsvSource(delimiterString = "|", value = {
            "[{\"user_id\": 0,\"first_name\": null, \"last_name\": null}] | NULL",
            "[{\"user_id\": 0,\"first_name\": \"Alice\", \"last_name\": null}] | Alice",
            "[{\"user_id\": 0,\"first_name\": null, \"last_name\": \"Smith\"}] | Smith",
            "[{\"user_id\": 0,\"first_name\": \"Alice\", \"last_name\": \"Smith\"}] | Alice Smith"
    }, nullValues = "NULL")
    void parseFromJson_shouldReturnCorrectEmployeeFullName(String json, String expectedResult) {
        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isNotEmpty();
        assertThat(actualResult.getFirst().fullName()).isEqualTo(expectedResult);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{", "{}", "["})
    void parseFromJson_shouldReturnEmptyList_whenJsonIsIncorrect() {
        String json = "{";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }

    @Test
    void parseFromJson_shouldReturnEmptyList_whenJsonArrayIsEmpty() {
        String json = "[]";

        List<Employee> actualResult = sut.parseFromJson(json);

        assertThat(actualResult).isEmpty();
    }
}