package com.example.controller;

import cn.hutool.core.io.FileUtil;
import com.example.common.Result;
import com.example.exception.CustomException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@RestController
@RequestMapping("/files")
public class fileController {
    private static final String filePath=System.getProperty("user.dir")+"/files/";

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result upload(MultipartFile file) throws IOException {
        System.out.println("接收到文件: " + (file != null ? file.getOriginalFilename() : "null"));
        System.out.println("文件大小: " + (file != null ? file.getSize() : "0"));

        if (file == null || file.isEmpty()) {
            return Result.error("文件不能为空");
        }
        if(FileUtil.isDirectory(filePath)){
            FileUtil.mkdir(filePath);
        }
        String fileName=System.currentTimeMillis()+"-"+file.getOriginalFilename();
        String realPath=filePath+fileName;
        FileUtil.writeBytes(file.getBytes(),realPath);
        String url= "http://localhost:9091/files/download/"+fileName;
        return Result.success(url);
    }


    /**
     * 文件下载
     */
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) {
        try {
            response.addHeader("Content-Disposition", "attachment;fileName=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            response.setContentType("application/octet-stream");
            byte[] bytes = FileUtil.readBytes(filePath + fileName);
            OutputStream os = response.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
        } catch (IOException e) {
            throw new CustomException("404","文件下载失败！");
        }
    }
}
