package com.example.edcspring.service.Impl;

import com.example.edcspring.entity.PredictResult;
import com.example.edcspring.entity.UserPredictionTask;
import com.example.edcspring.mapper.UserPredictionTaskMapper;
import com.example.edcspring.mapper.edcMapper;
import com.example.edcspring.service.PredictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;

import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.*;

@Service
public class PredictServiceImpl implements PredictService {

    @Autowired
    private edcMapper edcMapper;

    @Autowired
    private UserPredictionTaskMapper taskMapper;

    private static final String BASE_SCRIPT_PATH = "scripts/edc_models_202508/main";
    private static final String RESULT_PATH = BASE_SCRIPT_PATH + "/result/";
    private static final String EXE_PATH = BASE_SCRIPT_PATH + "/main.exe";
    private static final String OUTPUT_LOG = "output.log";
    private static final String ERROR_LOG = "error.log";

    // 线程池，支持多任务异步执行
    private final ExecutorService executorService = Executors.newFixedThreadPool(5);
    private final Semaphore modelRunLock = new Semaphore(1);
    @Override
    public List<PredictResult> getAllPredictResults() {
        return edcMapper.getPredictResult();
    }

    @Override
    public Map<String, String> predictDX(String input, String ifAD) {
        throw new RuntimeException("请使用带userId的接口");
    }

    private CompletableFuture<String> callExeFileAsync(String input, String ifAD, String modelType, String modelFolder) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                PredictResult record = getOrCreateRecord(input);
                String jsonFilePath = RESULT_PATH + record.getId();
                String outFilePath = "./result/" + record.getId();
                if (shouldRunModel(jsonFilePath, ifAD)) {
                    runModel(EXE_PATH, new File(BASE_SCRIPT_PATH), input, outFilePath, ifAD);
                }
                return readJsonFromFolder(jsonFilePath);
            } catch (Exception e) {
                return "Error processing string: " + e.getMessage();
            }
        }, executorService);
    }

    private PredictResult getOrCreateRecord(String input) {
        PredictResult record = edcMapper.findBySmile(input);
        if (record != null) {
            return record;
        }
        PredictResult newRecord = new PredictResult();
        newRecord.setSource(input);
        edcMapper.insertPredictResult(newRecord);
        return newRecord;
    }

    private boolean shouldRunModel(String jsonFilePath, String ifAD) {
        File resultFolder = new File(jsonFilePath);
        if (!resultFolder.isDirectory()) return true;

        File runJsonFile = new File(jsonFilePath, "runs.json");
        if (!runJsonFile.isFile()) return true;

        if ("AD".equals(ifAD)) {
            File adFolder = new File(jsonFilePath, "AD");
            if (!adFolder.isDirectory()) {
                return true;
            }
            File qualitativeFolder = new File(adFolder, "qualitative");
            File quantitativeFolder = new File(adFolder, "quantitative");
            if (qualitativeFolder.isDirectory() && quantitativeFolder.isDirectory()) {
                String[] qualitativeFiles = qualitativeFolder.list();
                String[] quantitativeFiles = quantitativeFolder.list();
                return (qualitativeFiles == null || qualitativeFiles.length == 0)
                        && (quantitativeFiles == null || quantitativeFiles.length == 0);
            } else {
                return true;
            }
        }
        return false;
    }

    private void runModel(String exePath, File workingDirectory, String input, String outFilePath, String ifAD) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>(Arrays.asList(exePath, "-i", input, "-o", outFilePath));
        if ("AD".equals(ifAD)) {
            command.add("-s");
        }

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workingDirectory);
        pb.redirectOutput(new File(OUTPUT_LOG));
        pb.redirectError(new File(ERROR_LOG));

        Process process = pb.start();
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("Process exited with code " + exitCode);
        }
    }

    private String readJsonFromFolder(String folderPath) {
        File folder = new File(folderPath);
        if (!folder.isDirectory()) return "Folder does not exist or is not a directory.";

        File[] jsonFiles = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (jsonFiles == null || jsonFiles.length == 0) return "No JSON files found in the folder.";

        try (BufferedReader br = new BufferedReader(new FileReader(jsonFiles[0]))) {
            StringBuilder jsonContent = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                jsonContent.append(line);
            }
            return jsonContent.toString();
        } catch (IOException e) {
            return "Error reading JSON file: " + e.getMessage();
        }
    }

    @Override
    public ResponseEntity<FileSystemResource> downloadPredictFile(String preType, String smiles, String fileName) {
        PredictResult record = edcMapper.findBySmile(smiles);
        if (record == null) return ResponseEntity.notFound().build();

        File file = new File(RESULT_PATH + record.getId() + "/" + fileName);
        if (!file.exists()) return ResponseEntity.notFound().build();

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName());
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(file.length())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(file));
    }

    @Override
    public ResponseEntity<ByteArrayResource> getEventImage(String preType, String smiles, String id) {
        try {
            PredictResult record = edcMapper.findBySmile(smiles);
            if (record == null) return ResponseEntity.notFound().build();
            String newPredictionType = preType.equals("DX") ? "qualitative" : "quantitative";
            File imageFile = new File(RESULT_PATH + record.getId() + "/AD/" + newPredictionType + "/" + id + ".png");
            if (!imageFile.exists()) return ResponseEntity.notFound().build();

            byte[] imageBytes = Files.readAllBytes(imageFile.toPath());
            ByteArrayResource resource = new ByteArrayResource(imageBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=image.png")
                    .contentType(MediaType.IMAGE_PNG)
                    .contentLength(imageBytes.length)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // --- 新增异步任务相关实现 ---

    @Override
    public long submitPredictionTask(int userId, String smiles, String ifAD) {
        UserPredictionTask task = new UserPredictionTask();
        task.setUserId(userId);
        task.setSmiles(smiles);
        task.setIfAD(ifAD);
        task.setStatus("pending");
        task.setResultData(null);

        PredictResult record = edcMapper.findBySmile(smiles);
        if (record == null) {
            record = new PredictResult();
            record.setSource(smiles);
            edcMapper.insertPredictResult(record);
        }
        task.setPredictResultId(record.getId());

        taskMapper.insertTask(task);

        executorService.submit(() -> {
            try {
                taskMapper.updateTaskStatusAndResult(task.getTaskId(), "processing", null);

                Map<String, String> resultMap = predictDXWithUserTask(userId, smiles, ifAD, task.getTaskId());

                // 这里不需要再次更新状态，predictDXWithUserTask已处理

            } catch (Exception e) {
                taskMapper.updateTaskStatusAndResult(task.getTaskId(), "failed", e.getMessage());
            }
        });

        return task.getTaskId();
    }



    @Override
    public List<UserPredictionTask> getTasksByUser(int userId) {
        return taskMapper.selectTasksByUserId(userId);
    }

    @Override
    public UserPredictionTask getTaskById(long taskId) {
        return taskMapper.selectByTaskId(taskId);
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    public Map<String, String> predictDXWithUserTask(int userId, String input, String ifAD, long taskId) {
        Map<String, String> response = new HashMap<>();
        PredictResult record = edcMapper.findBySmile(input);
        boolean needRunModel = true;

        if (record != null) {
            String jsonFilePath = RESULT_PATH + record.getId();
            if (!shouldRunModel(jsonFilePath, ifAD)) {
                needRunModel = false;
            }
        } else {
            record = new PredictResult();
            record.setSource(input);
            edcMapper.insertPredictResult(record);
        }

        // 这里不再插入任务，直接用传入的taskId更新状态和结果

        String result;

        if (needRunModel) {
            try {
                modelRunLock.acquire();

                taskMapper.updateTaskStatusAndResult(taskId, "processing", null);
                // 相对路径
                String relativeOutPath = "result/" + record.getId();
                // 再判断一次 防止并发
                String jsonFilePath = RESULT_PATH + record.getId();
                if (shouldRunModel(jsonFilePath, ifAD)) {
                    runModel(EXE_PATH, new File(BASE_SCRIPT_PATH), input, relativeOutPath, ifAD);
                }
                result = readJsonFromFolder(RESULT_PATH + record.getId());

                taskMapper.updateTaskStatusAndResult(taskId, "completed", result);

            } catch (Exception e) {
                taskMapper.updateTaskStatusAndResult(taskId, "failed", e.getMessage());
                response.put("error", "Error processing request: " + e.getMessage());
                return response;
            } finally {
                modelRunLock.release();
            }
        } else {
            result = readJsonFromFolder(RESULT_PATH + record.getId());
            taskMapper.updateTaskStatusAndResult(taskId, "completed", result);
        }

        response.put("result", result);
        response.put("ifAD", ifAD);
        return response;
    }


}
