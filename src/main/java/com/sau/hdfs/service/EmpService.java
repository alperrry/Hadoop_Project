package com.sau.hdfs.service;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataOutputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IOUtils;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.ui.Model;

import com.sau.hdfs.model.Emp;
import com.sau.hdfs.repository.EmpRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;


@Service
public class EmpService {
    @Autowired
    private EmpRepository empRepository;

    public String findAllEmp(Model model) {
        List<Emp> emps = empRepository.findAll();
        emps.forEach(emp -> emp.setImgUrl("http://localhost:9870/webhdfs/v1/user/hadoop/images/" + emp.getImgUrl() + "?op=OPEN"));
        model.addAttribute("emps", emps);
        return "index";}

    @Cacheable(value = "emp", key = "#empno")
    public String GetempById(@PathVariable Integer id, Model model) {
        Optional<Emp> emp = empRepository.findById(id);
        emp.ifPresent(e -> e.setImgUrl("http://localhost:9870/webhdfs/v1/user/hadoop/images/" + e.getImgUrl() + "?op=OPEN"));
        emp.ifPresent(e -> model.addAttribute("emp", e));
        return "emp";
    }
    @CachePut(value = "emp", key = "#emp.empno")
    public String addEmp(@ModelAttribute("emp") Emp emp, @RequestParam("img") MultipartFile file) {
        String fname = file.getOriginalFilename();
        Configuration conf = new Configuration();
        conf.set("fs.defaultFS", "hdfs://localhost:9000/");
        try {
            FileSystem fs = FileSystem.get(conf);
            Path path = new Path("/user/hadoop/images/" + fname);
            FSDataOutputStream out = fs.create(path, true);
            InputStream in = file.getInputStream();
            IOUtils.copyBytes(in, out, conf);
            emp.setImgUrl(fname);
            empRepository.save(emp);
        } catch (IOException e) {
            System.out.println("HDFS write error!");
        }
        return "redirect:/";
    }

}
