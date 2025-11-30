package io.tempo.json.converter.dao;

public interface DataSourceDAO {

    void reset();

    void setData(String json);

    String getData();
}
