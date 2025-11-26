package com.sau.hdfs.controller;

import com.sau.hdfs.model.Emp;
import com.sau.hdfs.service.EmpService;
import com.sau.hdfs.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/")
public class EmpController {

    @Autowired
    private EmpService empService;

    @GetMapping("")
    public String index(Model model) {
        return empService.findAllEmp(model);
    }
    @GetMapping("favicon.ico")
    @ResponseBody
    public void disableFavicon() {}
    @GetMapping("{empno}")
    public String emp(@PathVariable("empno") Integer empno, Model model) {
        return empService.GetempById(empno, model);
    }

    @GetMapping("add")
    public String addEmp(Model model) {
        model.addAttribute("emp", new Emp());
        return "add";
    }

    @PostMapping("add")
    public String saveEmp(@ModelAttribute("emp") Emp emp, @RequestParam("img") MultipartFile file) {
        return empService.addEmp(emp, file);
    }


}
