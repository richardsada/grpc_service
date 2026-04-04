package ru;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import com.google.protobuf.ByteString;
import com.google.protobuf.BytesValue;
import com.google.protobuf.Empty;
import kv.KVServiceGrpc;
import kv.Kv.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.config.TarantoolConfig;

import java.util.List;

public class KVServiceImpl extends KVServiceGrpc.KVServiceImplBase {

    private static final Logger logger = LoggerFactory.getLogger(KVServiceImpl.class);
    private final TarantoolDao dao;
    
    public KVServiceImpl(TarantoolConfig config) {
        this.dao = new TarantoolDao(config.getClient(), config.getTupleFactory());
    }

    private void validateKey(String key, StreamObserver<?> observer) {
        if (key == null || key.isEmpty()) {
            observer.onError(Status.INVALID_ARGUMENT
                    .withDescription("Key cannot be null or empty")
                    .asRuntimeException());
            throw new IllegalArgumentException();
        }
    }

    @Override
    public void put(PutRequest request, StreamObserver<Empty> responseObserver) {
        try {
            validateKey(request.getKey(), responseObserver);
            byte[] valueBytes = null;
            if (request.hasValue()) {
                valueBytes = request.getValue().getValue().toByteArray();
            }
            dao.put(request.getKey(), valueBytes);
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            logger.error("Put error for key={}", request.getKey(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void get(GetRequest request, StreamObserver<GetResponse> responseObserver) {
        try {
            validateKey(request.getKey(), responseObserver);
            

            byte[] value = dao.get(request.getKey());
            
            GetResponse.Builder builder = GetResponse.newBuilder();
            if (value != null) {
                builder.setValue(BytesValue.newBuilder()
                    .setValue(ByteString.copyFrom(value))
                    .build());
            } else {
                builder.setValue(BytesValue.newBuilder().build());
            }
            
            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            logger.error("Get error for key={}", request.getKey(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void delete(DeleteRequest request, StreamObserver<Empty> responseObserver) {
        try {
            validateKey(request.getKey(), responseObserver);
            dao.delete(request.getKey());
            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            logger.error("Delete error for key={}", request.getKey(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void range(RangeRequest request, StreamObserver<KVPair> responseObserver) {
        try {
            List<TarantoolDao.Pair> pairs = dao.range(request.getKeySince(), request.getKeyTo());
            for (TarantoolDao.Pair pair : pairs) {
                KVPair.Builder kvBuilder = KVPair.newBuilder().setKey(pair.key());
                BytesValue.Builder bytesBuilder = BytesValue.newBuilder();
                if (pair.value() != null) {
                    bytesBuilder.setValue(ByteString.copyFrom(pair.value()));
                }
                kvBuilder.setValue(bytesBuilder.build());
                responseObserver.onNext(kvBuilder.build());
            }
            responseObserver.onCompleted();
        } catch (Exception e) {
            logger.error("Range error from {} to {}", request.getKeySince(), request.getKeyTo(), e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void count(Empty request, StreamObserver<CountResponse> responseObserver) {
        try {
            long count = dao.count();
            responseObserver.onNext(CountResponse.newBuilder().setCount(count).build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            logger.error("Count error", e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }
}