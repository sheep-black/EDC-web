package com.example.edcspring.controller;

import com.example.edcspring.entity.UserPredictionTask;
import com.example.edcspring.service.PredictService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/predict/task")
public class UserPredictionTaskController {

    @Autowired
    private PredictService predictService;

    @PostMapping("/submit")
    public Map<String, Object> submitPredictionTask(@RequestBody Map<String, String> requestBody,
                                                    HttpServletRequest request) {
        String smiles = requestBody.get("smiles");
        String ifAD = requestBody.get("ifAD");
        // 从请求属性中获取 userId
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Map.of("success", false, "message", "未登录或身份认证失败");
        }
        long taskId = predictService.submitPredictionTask(userId, smiles, ifAD);

        return Map.of("success", true, "taskId", taskId);
    }

    @GetMapping("/list")
    public Object getUserPredictionTasks(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Map.of("success", false, "message", "未登录或身份认证失败");
        }

        List<UserPredictionTask> tasks = predictService.getTasksByUser(userId);
        return Map.of("success", true, "tasks", tasks);
    }

    @GetMapping("/{taskId}")
    public Object getTaskDetail(@PathVariable long taskId, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Map.of("success", false, "message", "未登录或身份认证失败");
        }

        UserPredictionTask task = predictService.getTaskById(taskId);
        if (task == null || task.getUserId() != userId) {
            return Map.of("success", false, "message", "无权限访问该任务或任务不存在");
        }

        return Map.of("success", true, "task", task);
    }
}
