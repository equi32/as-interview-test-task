package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JsonEmployeeMapRouterServiceTest {

    @Mock
    private JsonEmployeeMapService arrayJsonEmployeeMapService;

    @Mock
    private JsonEmployeeMapService dictionaryJsonEmployeeMapService;

    @Mock
    private JsonEmployeeMapService nestedJsonEmployeeMapService;

    private JsonEmployeeMapRouterService sut;

    @BeforeEach
    void setUp() {
        sut = new JsonEmployeeMapRouterService(
                List.of(arrayJsonEmployeeMapService, dictionaryJsonEmployeeMapService, nestedJsonEmployeeMapService),
                new ObjectMapper()
        );
    }

    @Test
    void map_shouldReturnEmployees_whenArrayJsonApplied() {
        String json = "[]";
        List<Employee> expectedResult = List.of(Employee.builder().id("100").build());

        when(arrayJsonEmployeeMapService.supports(any())).thenReturn(true);
        when(arrayJsonEmployeeMapService.parseFromJson(json)).thenReturn(expectedResult);

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEqualTo(expectedResult);
    }

    @Test
    void map_shouldReturnEmployees_whenDictionaryJsonApplied() {
        String json = "{\"users\":{}}";
        List<Employee> expectedResult = List.of(Employee.builder().id("100").build());

        when(dictionaryJsonEmployeeMapService.supports(any())).thenReturn(true);
        when(dictionaryJsonEmployeeMapService.parseFromJson(json)).thenReturn(expectedResult);

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEqualTo(expectedResult);
    }

    @Test
    void map_shouldReturnEmployees_whenNestedJsonApplied() {
        String json = "{\"data\":{\"employees\":[]}}";
        List<Employee> expectedResult = List.of(Employee.builder().id("100").build());

        when(nestedJsonEmployeeMapService.supports(any())).thenReturn(true);
        when(nestedJsonEmployeeMapService.parseFromJson(json)).thenReturn(expectedResult);

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEqualTo(expectedResult);
    }

    @Test
    void map_shouldReturnEmptyList_whenNoMapperSupportsJson() {
        String json = "{\"unknown\":true}";

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEmpty();
    }

    @Test
    void map_shouldReturnEmptyList_whenJsonIsMalformed() {
        String json = "{";

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEmpty();
    }
}
