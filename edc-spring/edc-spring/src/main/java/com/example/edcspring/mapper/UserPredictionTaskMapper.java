package com.example.edcspring.mapper;

import com.example.edcspring.entity.UserPredictionTask;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserPredictionTaskMapper {

    @Insert("INSERT INTO user_prediction_task (userId, smiles, ifAD, status, resultData, predictResultId) " +
            "VALUES (#{userId}, #{smiles}, #{ifAD}, #{status}, #{resultData}, #{predictResultId})")
    @Options(useGeneratedKeys = true, keyProperty = "taskId")
    int insertTask(UserPredictionTask task);

    @Select("SELECT taskId, userId, smiles, ifAD, status, resultData, predictResultId " +
            "FROM user_prediction_task WHERE userId = #{userId} ORDER BY taskId DESC LIMIT 10")
    List<UserPredictionTask> selectTasksByUserId(@Param("userId") int userId);


    @Select("SELECT taskId, userId, smiles, ifAD, status, resultData, predictResultId " +
            "FROM user_prediction_task WHERE taskId = #{taskId}")
    UserPredictionTask selectByTaskId(@Param("taskId") long taskId);


    @Update("UPDATE user_prediction_task SET status = #{status}, resultData = #{resultData} WHERE taskId = #{taskId}")
    int updateTaskStatusAndResult(@Param("taskId") long taskId,
                                  @Param("status") String status,
                                  @Param("resultData") String resultData);
}
