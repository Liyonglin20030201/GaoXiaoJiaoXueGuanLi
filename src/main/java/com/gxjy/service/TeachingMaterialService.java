package com.gxjy.service;

import com.gxjy.entity.TeachingMaterial;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface TeachingMaterialService {
    TeachingMaterial getById(Integer materialId);

    List<TeachingMaterial> getByCourseId(Integer courseId);

    List<TeachingMaterial> getByCourseIdWithTeacher(Integer courseId);

    List<TeachingMaterial> getByTeacherId(Integer teacherId);

    List<TeachingMaterial> getByStudentId(Integer studentId);

    TeachingMaterial uploadFile(Integer courseId, Integer teacherId, String title, 
                                 String description, MultipartFile file);

    boolean deleteFile(Integer materialId);

    boolean incrementDownloadCount(Integer materialId);

    boolean updateStatus(Integer materialId, Integer status);
}
