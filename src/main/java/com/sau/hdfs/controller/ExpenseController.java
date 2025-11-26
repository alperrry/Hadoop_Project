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
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/expense")
public class ExpenseController {
    @Autowired
    private ExpenseService expenseService;
    @Autowired
    private EmpRepository empRepository;

    @GetMapping("favicon.ico")
    @ResponseBody
    public void disableFavicon() {}
    /**
     * SAYFA (UI)
     * URL: /expense/{empno}
     */
    @GetMapping("/{empno:\\d+}")
    public String getEmployeeExpense(@PathVariable Integer empno, Model model) {
        try {
            // Çalışanı MySQL'den çek
            Optional<Emp> empOpt = empRepository.findById(empno);
            if (empOpt.isEmpty()) {
                model.addAttribute("error", "Employee not found with ID: " + empno);
                return "expense";
            }
            Emp employee = empOpt.get();
            model.addAttribute("employee", employee);
            model.addAttribute("empno", empno);

            // Manager bilgisi
            String managerName = "N/A";
            if (employee.getMgr() != null) {
                empRepository.findById(employee.getMgr()).ifPresent(mgr -> {
                    model.addAttribute("managerName", mgr.getEname());
                });
            } else {
                model.addAttribute("managerName", managerName);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error loading expense report: " + e.getMessage());
            e.printStackTrace();
        }
        return "expense";
    }

    /**
     * API → Empno'ya göre Spark + Cassandra harcamaları
     * UI burayı çağırıyor (fetch)
     * URL: /expense/api/{empno}
     */
    @GetMapping("/api/{empno:\\d+}")
    @ResponseBody
    public Map<String, Object> getEmployeeExpenseAPI(@PathVariable Integer empno) {
        System.out.println("API çağrıldı - empno: " + empno);

        // Service'den doğru empno ile veri çek
        List<Map<String, Object>> expenses = expenseService.getExpensesByUser(Integer.valueOf(empno));

        // Total hesapla
        double total = expenses.stream()
                .mapToDouble(exp -> {
                    Object payment = exp.get("payment");
                    return payment != null ? Double.parseDouble(payment.toString()) : 0.0;
                })
                .sum();

        System.out.println("Toplam harcama: " + total + " - Satır sayısı: " + expenses.size());

        return Map.of(
                "total_expense", total,
                "expenses", expenses
        );
    }

    /**
     * Tüm harcamaları JSON döner (debug için)
     * URL: /expense/all?empno=7499
     */
    @GetMapping("/all")
    @ResponseBody
    public Map<String, Object> getAllExpenses(@RequestParam(required = false) Integer empno) {
        if (empno == null) {
            return Map.of("error", "empno parametresi gerekli");
        }
        var expenses = expenseService.getExpensesByUser(Integer.valueOf(empno));
        return Map.of(
                "count", expenses.size(),
                "expenses", expenses
        );
    }
}