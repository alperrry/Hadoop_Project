package com.sau.hdfs.controller;

import com.sau.hdfs.model.Emp;
import com.sau.hdfs.repository.EmpRepository;
import com.sau.hdfs.service.EmpService;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataOutputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

@Controller
public class EmpController {
    @Autowired
    private EmpService empService;

    // Get all
    @GetMapping("/")
    public String index(Model model) {
        return empService.findAllEmp(model);
    }

    // Get by id
    @GetMapping("/{id}")
    public String emp(@PathVariable Integer id, Model model) {
        return empService.GetempById(id, model);
    }

    // Create
    @GetMapping("/add")
    public String addEmp(Model model) {
        model.addAttribute("emp", new Emp());
        return "add";
    }

    @PostMapping("/add")
    public String addEmp(@ModelAttribute("emp") Emp emp, @RequestParam("img") MultipartFile file) {
        return empService.addEmp(emp, file);
    }
}