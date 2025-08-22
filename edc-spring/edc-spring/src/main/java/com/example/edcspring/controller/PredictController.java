package com.example.edcspring.controller;

import com.example.edcspring.entity.PredictResult;
import com.example.edcspring.service.PredictService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class PredictController {

    @Autowired
    private PredictService predictService;

    @GetMapping("/getPredictResult")
    public List<PredictResult> getPredictResult() {
        return predictService.getAllPredictResults();
    }

    @GetMapping("/downloadPredict")
    public ResponseEntity<FileSystemResource> downloadFile(
            @RequestParam String PreType,
            @RequestParam String smiles,
            @RequestParam String fileName) {
        return predictService.downloadPredictFile(PreType, smiles, fileName);
    }

    @GetMapping("/getEventImage")
    public ResponseEntity<ByteArrayResource> getEventImage(
            @RequestParam String PreType,
            @RequestParam String smiles,
            @RequestParam String id) {
        return predictService.getEventImage(PreType, smiles, id);
    }

    // 删除任务状态查询接口
    // @GetMapping("/status/{taskId}")
    // public Map<String, Object> getTaskStatus(@PathVariable String taskId) { ... }
}
