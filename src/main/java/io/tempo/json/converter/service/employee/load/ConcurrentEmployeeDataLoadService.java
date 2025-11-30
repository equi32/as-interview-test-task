package io.tempo.json.converter.service.employee.load;

import io.tempo.json.converter.dao.DataSourceDAO;
import io.tempo.json.converter.dto.Employee;
import io.tempo.json.converter.service.employee.map.MapRouterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class ConcurrentEmployeeDataLoadService implements EmployeeDataLoadService {

    private final MapRouterService<Employee> mapRouterService;

    private final List<DataSourceDAO> dataSources;

    @Autowired
    public ConcurrentEmployeeDataLoadService(
            MapRouterService<Employee> mapRouterService,
            List<DataSourceDAO> dataSources
    ) {
        this.mapRouterService = mapRouterService;
        this.dataSources = dataSources;
    }

    @Override
    public List<Employee> getAllEmployees() {
        List<Employee> result = new CopyOnWriteArrayList<>();

        dataSources.forEach(source ->
                CompletableFuture.runAsync(() -> {
                    try {
                        String json = source.getData();
                        List<Employee> employees = mapRouterService.map(json);
                        result.addAll(employees);
                    } catch (Exception e) {
                    }
                })
        );

        return new ArrayList<>(result);
    }
}
