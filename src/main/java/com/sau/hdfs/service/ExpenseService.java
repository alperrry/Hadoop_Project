package com.sau.hdfs.service;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.apache.spark.sql.functions.col;

@Service
public class ExpenseService {

    @Autowired
    private SparkSession sparkSession;

    private static final String KEYSPACE = "test";
    private static final String TABLE = "expenses";

    /**
     * Belirli bir empno için tüm harcamaları getir ve toplamı hesapla
     */
    public Map<String, Object> getUserExpenseReport(int empno) {
        Map<String, Object> report = new HashMap<>();

        try {
            // Cassandra'dan Spark ile veriyi çek
            Dataset<Row> expensesDF = sparkSession.read()
                    .format("org.apache.spark.sql.cassandra")
                    .option("keyspace", KEYSPACE)
                    .option("table", TABLE)
                    .load()
                    .filter(col("empno").equalTo(empno)); // DOĞRU FİLTRELEME

            // Toplam harcamayı hesapla
            Row totalRow = expensesDF.selectExpr("sum(payment) as total").first();
            double totalExpense = totalRow.isNullAt(0) ? 0.0 : totalRow.getDouble(0);

            // Harcama kayıtlarını Java listesine dönüştür
            List<Map<String, Object>> expenses = expensesDF.collectAsList().stream()
                    .map(row -> {
                        Map<String, Object> expense = new HashMap<>();
                        expense.put("empno", row.getAs("empno"));
                        expense.put("datetime", row.getAs("datetime")); // DOĞRU KOLON
                        expense.put("description", row.getAs("description"));
                        expense.put("type", row.getAs("type"));
                        expense.put("count", row.getAs("count"));
                        expense.put("payment", row.getAs("payment"));
                        return expense;
                    })
                    .collect(Collectors.toList());

            report.put("total_expense", totalExpense);
            report.put("expenses", expenses);
            report.put("count", expenses.size());

        } catch (Exception e) {
            System.err.println("Error reading from Cassandra: " + e.getMessage());
            e.printStackTrace();
            report.put("total_expense", 0.0);
            report.put("expenses", List.of());
            report.put("count", 0);
        }

        return report;
    }

    /**
     * Tüm harcamaları getir
     */
    public List<Map<String, Object>> getAllExpenses() {
        try {
            Dataset<Row> expensesDF = sparkSession.read()
                    .format("org.apache.spark.sql.cassandra")
                    .option("keyspace", KEYSPACE)
                    .option("table", TABLE)
                    .load();

            return expensesDF.collectAsList().stream()
                    .map(row -> {
                        Map<String, Object> expense = new HashMap<>();
                        expense.put("empno", row.getAs("empno"));      // FIX
                        expense.put("datetime", row.getAs("datetime")); // FIX
                        expense.put("description", row.getAs("description"));
                        expense.put("type", row.getAs("type"));
                        expense.put("count", row.getAs("count"));
                        expense.put("payment", row.getAs("payment"));
                        return expense;
                    })
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.err.println("Error reading all expenses: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }
}
