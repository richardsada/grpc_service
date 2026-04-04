package ru;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import ru.config.TarantoolConfig;

public class Main {
    public static void main(String[] args) {
        TarantoolConfig tarantoolConfig = null;
        
        try {
            tarantoolConfig = new TarantoolConfig();
        } catch (Exception e) {
            System.err.println("Failed to connect to Tarantool: " + e.getMessage());
            System.err.println("Please ensure Tarantool is running on localhost:3301");
            System.exit(1);
        }
        
        final TarantoolConfig finalTarantoolConfig = tarantoolConfig;
        int port = 9090;
        
        try {
            Server server = ServerBuilder.forPort(port)
                    .addService(new KVServiceImpl(finalTarantoolConfig))
                    .build();
            
            server.start();
            System.out.println("gRPC server started on port " + port);
            
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down gRPC server...");
                server.shutdown();
                if (finalTarantoolConfig != null) {
                    try {
                        finalTarantoolConfig.close();
                    } catch (Exception e) {
                        System.err.println("Error closing Tarantool: " + e.getMessage());
                    }
                }
            }));
            
            server.awaitTermination();
        } catch (Exception e) {
            System.err.println("Failed to start gRPC server: " + e.getMessage());
            System.exit(1);
        }
    }
}