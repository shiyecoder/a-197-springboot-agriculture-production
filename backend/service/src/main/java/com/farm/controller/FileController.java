package com.farm.controller;

import cn.hutool.core.util.IdUtil;
import com.farm.common.BizException;
import com.farm.common.R;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传接口（统一保存到 D:/设施农业智慧生产大数据平台的设计与实现/uploads/&lt;biz&gt;/）
 */
@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${farm.upload.base-dir}")
    private String baseDir;
    @Value("${farm.upload.url-prefix}")
    private String urlPrefix;

    @PostMapping("/upload")
    public R<?> upload(@RequestParam("file") MultipartFile file,
                       @RequestParam(value = "biz", defaultValue = "common") String biz) {
        if (file.isEmpty()) throw new BizException("文件为空");
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String fileName = IdUtil.fastSimpleUUID() + ext;

        File dir = new File(baseDir, biz);
        if (!dir.exists() && !dir.mkdirs()) throw new BizException("创建目录失败");
        File dest = new File(dir, fileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new BizException("文件保存失败: " + e.getMessage());
        }
        Map<String,Object> data = new HashMap<>();
        // 前端可直接通过该 URL 访问
        data.put("url", urlPrefix + "/" + biz + "/" + fileName);
        data.put("name", original);
        data.put("size", file.getSize());
        return R.ok(data);
    }
}
