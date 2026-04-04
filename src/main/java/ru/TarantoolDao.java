package ru;

import io.tarantool.driver.api.TarantoolClient;
import io.tarantool.driver.api.TarantoolResult;
import io.tarantool.driver.api.conditions.Conditions;
import io.tarantool.driver.api.tuple.TarantoolTuple;
import io.tarantool.driver.api.tuple.TarantoolTupleFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TarantoolDao {
    private static final Logger log = LoggerFactory.getLogger(TarantoolDao.class);
    private static final String SPACE_NAME = "KV";

    private final TarantoolClient<TarantoolTuple, TarantoolResult<TarantoolTuple>> client;
    private final TarantoolTupleFactory tupleFactory;

    public TarantoolDao(TarantoolClient<TarantoolTuple, TarantoolResult<TarantoolTuple>> client,
                        TarantoolTupleFactory tupleFactory) {
        this.client = client;
        this.tupleFactory = tupleFactory;
    }


    public void put(String key, byte[] value) {

        TarantoolTuple tuple = tupleFactory.create(key, value);
        client.space(SPACE_NAME).replace(tuple).join();
        log.debug("Put key={}, valueIsNull={}", key, value == null);
    }

    public byte[] get(String key) {
        Conditions conditions = Conditions.equals("key", key);
        TarantoolResult<TarantoolTuple> result = client.space(SPACE_NAME).select(conditions).join();
        if (result.isEmpty()) {
            log.debug("Key {} not found", key);
            return null;
        }
        TarantoolTuple tuple = result.get(0);
        Object valueObj = tuple.getObject("value");
        byte[] bytes = extractBytes(valueObj);
        log.debug("Get key={}, found=true, valueIsNull={}", key, bytes == null);
        return bytes;
    }

    private byte[] extractBytes(Object obj) {
        if (obj == null) return null;


        if (obj instanceof Optional) {
            Optional<?> opt = (Optional<?>) obj;
            obj = opt.orElse(null);
            if (obj == null) return null;
        }

        if (obj instanceof byte[]) {
            return (byte[]) obj;
        }
        log.warn("Unexpected value type: {}", obj.getClass());
        return null;
    }

    public void delete(String key) {
        Conditions conditions = Conditions.equals("key", key);
        client.space(SPACE_NAME).delete(conditions).join();
        log.debug("Deleted key={}", key);
    }

    public List<Pair> range(String keySince, String keyTo) {
        List<Pair> result = new ArrayList<>();

        try {
            Conditions conditions = Conditions.greaterOrEquals("key", keySince);
            TarantoolResult<TarantoolTuple> tuples = client.space(SPACE_NAME)
                    .select(conditions)
                    .join();

            for (TarantoolTuple tuple : tuples) {
                String currentKey = tuple.getString("key");


                if (currentKey.compareTo(keyTo) > 0) {
                    break;
                }

                Object valObj = tuple.getObject("value");
                byte[] value = extractBytes(valObj);

                result.add(new Pair(currentKey, value));
            }

            log.debug("Range from '{}' to '{}' returned {} entries", keySince, keyTo, result.size());

        } catch (Exception e) {
            log.error("Error during range from {} to {}", keySince, keyTo, e);
        }

        return result;
    }


    public long count() {
        List<?> result = client.call("box.space." + SPACE_NAME + ":count", List.of()).join();
        long count = result.isEmpty() ? 0 : ((Number) result.get(0)).longValue();
        log.debug("Count = {}", count);
        return count;
    }



        public record Pair(String key, byte[] value) {
    }
}