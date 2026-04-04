package ru;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import kv.KVServiceGrpc;
import kv.Kv.*;

import com.google.protobuf.ByteString;
import com.google.protobuf.BytesValue;
import com.google.protobuf.Empty;

import java.nio.charset.StandardCharsets;
import java.util.Iterator;

public class TestClient {
    public static void main(String[] args) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext().build();
        
        KVServiceGrpc.KVServiceBlockingStub stub = KVServiceGrpc.newBlockingStub(channel);

        byte[] valueBytes = "TestValue123".getBytes(StandardCharsets.UTF_8);
        stub.put(PutRequest.newBuilder()
                .setKey("testkey")
                .setValue(BytesValue.newBuilder()
                        .setValue(ByteString.copyFrom(valueBytes))
                        .build())
                .build());
        System.out.println("Put выполнен");


        stub.put(PutRequest.newBuilder()
                .setKey("testNoVal")
                .build());
        System.out.println("Put(без значения) выполнен");


        GetResponse getResp1 = stub.get(GetRequest.newBuilder().setKey("testkey").build());
        String val1 = getResp1.getValue().getValue().toStringUtf8();
        System.out.println("Get('testkey') = " + val1);
        System.out.println("Есть значение? - " + !val1.isEmpty());


        GetResponse getResp2 = stub.get(GetRequest.newBuilder().setKey("testNoVal").build());
        String val2 = getResp2.getValue().getValue().toStringUtf8();
        System.out.println("Get('testNoVal') = " + val2);
        System.out.println("Есть значение? - " + !val2.isEmpty());


        Iterator<KVPair> iter = stub.range(RangeRequest.newBuilder()
                .setKeySince("a").setKeyTo("z").build());
        int count = 0;
        while (iter.hasNext()) {
            KVPair pair = iter.next();
            String key = pair.getKey();
            String val = "";
            if (pair.hasValue() && !pair.getValue().getValue().isEmpty()) {
                val = pair.getValue().getValue().toStringUtf8();
            }
            System.out.println("Range[" + count + "]: " + key + " = " + val);
            count++;
        }
        System.out.println("Range = " + count + " entries");


        CountResponse cnt = stub.count(Empty.getDefaultInstance());
        System.out.println("Count = " + cnt.getCount() + " entries");


        stub.delete(DeleteRequest.newBuilder().setKey("testkey").build());
        System.out.println("Delete выполнен");

        CountResponse cnt2 = stub.count(Empty.getDefaultInstance());
        System.out.println("Count = " + cnt2.getCount() + " entries");

        channel.shutdown();
    }
}