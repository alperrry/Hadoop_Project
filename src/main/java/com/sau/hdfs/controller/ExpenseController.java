package com.sau.hdfs.controller;

import com.sau.hdfs.model.Emp;
import com.sau.hdfs.repository.EmpRepository;
import com.sau.hdfs.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/expense")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private EmpRepository empRepository;

    /**
     * SAYFA GÖRÜNÜMÜ
     * URL: /expense/{empno}
     */
    @GetMapping("/{empno:\\d+}")
    public String getEmployeeExpense(@PathVariable Integer empno, Model model) {
        try {
            // 1) Çalışanı MySQL'den çek
            Optional<Emp> empOpt = empRepository.findById(empno);

            if (empOpt.isEmpty()) {
                model.addAttribute("error", "Employee not found with ID: " + empno);
                return "expense";
            }

            Emp employee = empOpt.get();

            // 2) Harcama raporunu Spark + Cassandra'dan çek
            Map<String, Object> expenseReport = expenseService.getUserExpenseReport(empno);

            // 3) Manager bilgisi
            String managerName = "N/A";
            if (employee.getMgr() != null) {
                empRepository.findById(employee.getMgr()).ifPresent(mgr -> {
                    model.addAttribute("managerName", mgr.getEname());
                });
            }

            // 4) Model verileri
            model.addAttribute("employee", employee);
            model.addAttribute("managerName", managerName);
            model.addAttribute("totalExpense", expenseReport.get("total_expense"));
            model.addAttribute("expenses", expenseReport.get("expenses"));
            model.addAttribute("expenseCount", expenseReport.get("count"));
            model.addAttribute("empno", empno);

        } catch (Exception e) {
            model.addAttribute("error", "Error loading expense report: " + e.getMessage());
            e.printStackTrace();
        }

        return "expense";
    }

    /**
     * API versiyonu
     * URL: /expense/api/{empno}
     */
    @GetMapping("/api/{empno:\\d+}")
    @ResponseBody
    public Map<String, Object> getEmployeeExpenseAPI(@PathVariable Integer empno) {
        return expenseService.getUserExpenseReport(empno);
    }

    /**
     * Tüm harcamaları JSON döner
     * URL: /expense/all
     */
    @GetMapping("/all")
    @ResponseBody
    public Map<String, Object> getAllExpenses() {
        var expenses = expenseService.getAllExpenses();
        return Map.of("count", expenses.size(), "expenses", expenses);
    }
}
