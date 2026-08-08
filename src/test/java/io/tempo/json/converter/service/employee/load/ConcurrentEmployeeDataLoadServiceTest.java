package io.tempo.json.converter.service.employee.load;

import io.tempo.json.converter.dao.*;
import io.tempo.json.converter.dto.Employee;
import io.tempo.json.converter.service.employee.map.MapRouterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConcurrentEmployeeDataLoadServiceTest {

    private static final String FIRST_SOURCE_JSON_STRING = "firstSourceJsonString";
    private static final String SECOND_SOURCE_JSON_STRING = "secondSourceJsonString";
    private static final String THIRD_SOURCE_JSON_STRING = "thirdSourceJsonString";
    private static final String FOURTH_SOURCE_JSON_STRING = "fourthSourceJsonString";
    private static final String NUMBERED_JSON_STRING = "JSON-";

    @Mock
    private LegacySystemSourceDAO firstSourceDAO;

    @Mock
    private DesignSourceDAO secondSourceDAO;

    @Mock
    private EngineeringSourceDAO thirdSourceDAO;

    @Mock
    private SecuritySourceDAO fourthSourceDAO;

    @Mock
    private MapRouterService<Employee> mapRouterService;

    private ConcurrentEmployeeDataLoadService sut;

    @BeforeEach
    void setUp() {
        sut = new ConcurrentEmployeeDataLoadService(
                mapRouterService,
                List.of(firstSourceDAO, secondSourceDAO, thirdSourceDAO, fourthSourceDAO)
        );
    }

    @Test
    void getAllEmployees_shouldReturnAllEmployees() {
        Employee firstEmployee = Employee.builder().id("1").build();
        Employee secondEmployee = Employee.builder().id("2").build();
        Employee thirdEmployee = Employee.builder().id("U-1").build();
        Employee fourthEmployee = Employee.builder().id("U-1").build();
        Employee fifthEmployee = Employee.builder().id("U-2").build();

        List<Employee> firstSourceEmployees = List.of(firstEmployee, secondEmployee);
        List<Employee> secondSourceEmployees = List.of(thirdEmployee);
        List<Employee> thirdSourceEmployees = List.of(fourthEmployee, fifthEmployee);
        List<Employee> fourthSourceEmployees = List.of();

        when(firstSourceDAO.getData()).thenReturn(FIRST_SOURCE_JSON_STRING);
        when(secondSourceDAO.getData()).thenReturn(SECOND_SOURCE_JSON_STRING);
        when(thirdSourceDAO.getData()).thenReturn(THIRD_SOURCE_JSON_STRING);
        when(fourthSourceDAO.getData()).thenReturn(FOURTH_SOURCE_JSON_STRING);

        when(mapRouterService.map(FIRST_SOURCE_JSON_STRING)).thenReturn(firstSourceEmployees);
        when(mapRouterService.map(SECOND_SOURCE_JSON_STRING)).thenReturn(secondSourceEmployees);
        when(mapRouterService.map(THIRD_SOURCE_JSON_STRING)).thenReturn(thirdSourceEmployees);
        when(mapRouterService.map(FOURTH_SOURCE_JSON_STRING)).thenReturn(fourthSourceEmployees);

        List<Employee> actualResult = sut.getAllEmployees();
        assertThat(actualResult)
                .containsExactlyInAnyOrder(firstEmployee, secondEmployee, thirdEmployee, fourthEmployee, fifthEmployee);
    }

    @Test
    void getAllEmployees_shouldKeepStructurallyDuplicateEmployeesFromDifferentSources() {
        Employee firstEmployee = Employee.builder().id("U-1").build();
        Employee secondEmployee = Employee.builder().id("U-1").build();
        Employee thirdEmployee = Employee.builder().id("U-2").build();

        List<Employee> firstSourceEmployees = List.of(firstEmployee);
        List<Employee> secondSourceEmployees = List.of(secondEmployee, thirdEmployee);

        when(firstSourceDAO.getData()).thenReturn(FIRST_SOURCE_JSON_STRING);
        when(secondSourceDAO.getData()).thenReturn(SECOND_SOURCE_JSON_STRING);

        when(mapRouterService.map(FIRST_SOURCE_JSON_STRING)).thenReturn(firstSourceEmployees);
        when(mapRouterService.map(SECOND_SOURCE_JSON_STRING)).thenReturn(secondSourceEmployees);

        List<Employee> actualResult = sut.getAllEmployees();

        assertThat(actualResult).containsExactlyInAnyOrder(firstEmployee, secondEmployee, thirdEmployee);
    }

    @Test
    void getAllEmployees_shouldReturnFullEmployeesList_withManySources() {
        List<DataSourceDAO> sources = new ArrayList<>();
        List<Employee> expectedResult = new ArrayList<>();

        for (int i = 1; i <= 100; i++) {
            DataSourceDAO dataSourceDAO = Mockito.mock(DataSourceDAO.class);
            sources.add(dataSourceDAO);

            String json = NUMBERED_JSON_STRING + i;
            Employee employee = Employee.builder().id(String.valueOf(i)).build();
            expectedResult.add(employee);

            when(dataSourceDAO.getData())
                    .thenAnswer(input -> {
                        Thread.sleep(new Random().nextInt(100));
                        System.out.println("Result returned: " + Thread.currentThread().getName());
                        return json;
                    });
            when(mapRouterService.map(json)).thenReturn(List.of(employee));
        }

        List<Employee> actualResult = new ConcurrentEmployeeDataLoadService(mapRouterService, sources).getAllEmployees();

        assertThat(actualResult)
                .containsExactlyInAnyOrder(expectedResult.toArray(new Employee[0]));
    }
}