package io.tempo.json.converter.service.employee.map;

import io.tempo.json.converter.dto.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
class JsonEmployeeMapRouterServiceTest {

    @MockitoBean
    private ArrayJsonEmployeeMapService arrayJsonEmployeeMapService;

    @MockitoBean
    private NestedJsonEmployeeMapService nestedJsonEmployeeMapService;

    @MockitoBean
    private DictionaryJsonEmployeeMapService dictionaryJsonEmployeeMapService;

    @Autowired
    private JsonEmployeeMapRouterService sut;

    @Test
    void map_shouldReturnEmployees_whenArrayJsonApplied() {
        String json = "[]";
        List<Employee> expectedResult = List.of(Employee.builder().id("100").build());

        when(arrayJsonEmployeeMapService.parseFromJson(json)).thenReturn(expectedResult);

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEqualTo(expectedResult);
    }

    @Test
    void map_shouldReturnEmployees_whenDictionaryJsonApplied() {
        String json = "{\"users\":{}}";
        List<Employee> expectedResult = List.of(Employee.builder().id("100").build());

        when(dictionaryJsonEmployeeMapService.parseFromJson(json)).thenReturn(expectedResult);

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEqualTo(expectedResult);
    }

    @Test
    void map_shouldReturnEmployees_whenNestedJsonApplied() {
        String json = "{\"data\":{\"employees\":[]}}";
        List<Employee> expectedResult = List.of(Employee.builder().id("100").build());

        when(nestedJsonEmployeeMapService.parseFromJson(json)).thenReturn(expectedResult);

        List<Employee> actualResult = sut.map(json);

        assertThat(actualResult).isEqualTo(expectedResult);
    }
}