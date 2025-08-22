package com.example.edcspring.entity;

public class UserPredictionTask {
    private long taskId;
    private int userId;
    private String smiles;
    private String ifAD;     // "AD" 或 "noAD"
    private String status;   // 任务状态：pending, completed, timeout等
    private String resultData;
    private Integer predictResultId; // 新增字段，关联predict_result表id

    // getter 和 setter

    public long getTaskId() {
        return taskId;
    }

    public void setTaskId(long taskId) {
        this.taskId = taskId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getSmiles() {
        return smiles;
    }

    public void setSmiles(String smiles) {
        this.smiles = smiles;
    }

    public String getIfAD() {
        return ifAD;
    }

    public void setIfAD(String ifAD) {
        this.ifAD = ifAD;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResultData() {
        return resultData;
    }

    public void setResultData(String resultData) {
        this.resultData = resultData;
    }

    public Integer getPredictResultId() {
        return predictResultId;
    }

    public void setPredictResultId(Integer predictResultId) {
        this.predictResultId = predictResultId;
    }
}
