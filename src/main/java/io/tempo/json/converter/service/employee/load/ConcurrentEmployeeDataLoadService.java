package io.tempo.json.converter.service.employee.load;

import io.tempo.json.converter.dao.DataSourceDAO;
import io.tempo.json.converter.dto.Employee;
import io.tempo.json.converter.service.employee.map.MapRouterService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ConcurrentEmployeeDataLoadService implements EmployeeDataLoadService {

    private static final Logger log = LoggerFactory.getLogger(ConcurrentEmployeeDataLoadService.class);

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
        List<CompletableFuture<List<Employee>>> futures = dataSources.stream()
                .map(source -> CompletableFuture.supplyAsync(() -> loadFrom(source)))
                .toList();

        return futures.stream()
                .map(CompletableFuture::join)
                .flatMap(List::stream)
                .toList();
    }

    private List<Employee> loadFrom(DataSourceDAO source) {
        try {
            return mapRouterService.map(source.getData());
        } catch (Exception exception) {
            log.error("Failed to load employees from {}", source.getClass().getSimpleName(), exception);
            return Collections.emptyList();
        }
    }
}
