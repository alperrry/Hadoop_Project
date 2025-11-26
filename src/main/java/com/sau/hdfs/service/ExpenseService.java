package com.sau.hdfs.service;
import org.apache.spark.sql.functions.*;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static org.apache.spark.sql.functions.col;

@Service
public class ExpenseService {

    @Autowired
    private SparkSession sparkSession;

    private static final String KEYSPACE = "test";
    private static final String TABLE = "expenses";

    /**
     * Cassandra -> Spark -> List<Map> DÖNER
     */


    public List<Map<String, Object>> getExpensesByUser(Integer userId) {
        try {
            // Spark Cassandra tablosunu oku
            Dataset<Row> df = sparkSession.read()
                    .format("org.apache.spark.sql.cassandra")
                    .option("keyspace", KEYSPACE)
                    .option("table", TABLE)
                    .load();

            // Spark tarafında filtreleme yap (WHERE yerine filter())
            Dataset<Row> filteredDf = df.filter(col("empno").equalTo(userId));

            // DataFrame içeriğini göster (debug)
            filteredDf.printSchema();
            filteredDf.show(false);
            System.out.println("Total rows for user " + userId + ": " + filteredDf.count());

            // Java List'e çevir
            return filteredDf.collectAsList().stream()
                    .map(row -> {
                        Map<String, Object> m = new HashMap<>();
                        m.put("empno", row.getAs("empno"));
                        m.put("datetime", row.getAs("datetime"));
                        m.put("count", row.getAs("count"));
                        m.put("description", row.getAs("description"));
                        m.put("payment", row.getAs("payment"));
                        m.put("type", row.getAs("type"));
                        return m;
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("SPARK → CASSANDRA READ ERROR FOR USER: " + userId);
            e.printStackTrace();
            return List.of();
        }
    }
}
