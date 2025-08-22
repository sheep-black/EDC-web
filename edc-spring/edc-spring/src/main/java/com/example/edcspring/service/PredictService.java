package com.example.edcspring.service;

import com.example.edcspring.entity.PredictResult;
import com.example.edcspring.entity.UserPredictionTask;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

public interface PredictService {

    List<PredictResult> getAllPredictResults();

    // 现有同步DX预测接口
    Map<String, String> predictDX(String input, String ifAD);

    // 新增：异步提交预测任务，返回任务ID
    long submitPredictionTask(int userId, String smiles, String ifAD);

    // 新增：查询用户所有任务列表
    List<UserPredictionTask> getTasksByUser(int userId);

    // 新增：查询单个任务详情
    UserPredictionTask getTaskById(long taskId);

    ResponseEntity<FileSystemResource> downloadPredictFile(String preType, String smiles, String fileName);

    ResponseEntity<ByteArrayResource> getEventImage(String preType, String smiles, String id);

    Map<String, String> predictDXWithUserTask(int userId, String input, String ifAD, long taskId);

}
