package com.sau.hdfs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {
        org.springframework.boot.autoconfigure.cassandra.CassandraAutoConfiguration.class,
        org.springframework.boot.autoconfigure.data.cassandra.CassandraDataAutoConfiguration.class
})
@EnableCaching
@ComponentScan(basePackages = {
        "com.sau.hdfs.config",
        "com.sau.hdfs.controller",
        "com.sau.hdfs.service",
        "com.sau.hdfs.repository",
        "com.sau.hdfs.model"
})
public class HdfsApplication {

    public static void main(String[] args) {
        // Spark Driver Host Binding Fix
        System.setProperty("spark.driver.host", "127.0.0.1");
        System.setProperty("spark.driver.port", "4040");

        SpringApplication.run(HdfsApplication.class, args);

        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║  HDFS Application Started Successfully  ║");
        System.out.println("║  Server: http://localhost:7070         ║");
        System.out.println("║  Spark UI: http://localhost:4040       ║");
        System.out.println("╚════════════════════════════════════════╝");
    }
}