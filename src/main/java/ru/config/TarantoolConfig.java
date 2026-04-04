package ru.config;

import io.tarantool.driver.api.TarantoolClient;
import io.tarantool.driver.api.TarantoolClientFactory;
import io.tarantool.driver.api.TarantoolResult;
import io.tarantool.driver.api.tuple.DefaultTarantoolTupleFactory;
import io.tarantool.driver.api.tuple.TarantoolTuple;
import io.tarantool.driver.api.tuple.TarantoolTupleFactory;

public class TarantoolConfig {

    private final TarantoolClient<TarantoolTuple, TarantoolResult<TarantoolTuple>> client;
    private final TarantoolTupleFactory tupleFactory;

    public TarantoolConfig() {
        this.client = TarantoolClientFactory.createClient()
                .withAddress("localhost", 3301)
                .build();

        this.tupleFactory = new DefaultTarantoolTupleFactory(
                client.getConfig().getMessagePackMapper()
        );

        System.out.println(" Подключено к Tarantool ");
    }

    public TarantoolClient<TarantoolTuple, TarantoolResult<TarantoolTuple>> getClient() {
        return client;
    }

    public TarantoolTupleFactory getTupleFactory() {
        return tupleFactory;
    }

    public void close() throws Exception {
        if (client != null) {
            client.close();
        }
    }
}