package com.gxjy.service.impl;

import com.gxjy.dao.TeachingMaterialMapper;
import com.gxjy.entity.TeachingMaterial;
import com.gxjy.service.TeachingMaterialService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TeachingMaterialServiceImpl implements TeachingMaterialService {

    private static final Logger logger = LogManager.getLogger(TeachingMaterialServiceImpl.class);

    @Autowired
    private TeachingMaterialMapper teachingMaterialMapper;

    private static final String UPLOAD_DIR = "upload" + File.separator + "teaching_material";

    @Override
    @Transactional(readOnly = true)
    public TeachingMaterial getById(Integer materialId) {
        return teachingMaterialMapper.selectByPrimaryKey(materialId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeachingMaterial> getByCourseId(Integer courseId) {
        return teachingMaterialMapper.selectByCourseId(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeachingMaterial> getByCourseIdWithTeacher(Integer courseId) {
        return teachingMaterialMapper.selectByCourseIdWithTeacher(courseId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeachingMaterial> getByTeacherId(Integer teacherId) {
        return teachingMaterialMapper.selectByTeacherId(teacherId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeachingMaterial> getByStudentId(Integer studentId) {
        return teachingMaterialMapper.selectByStudentId(studentId);
    }

    @Override
    public TeachingMaterial uploadFile(Integer courseId, Integer teacherId, String title,
                                       String description, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        try {
            String originalFileName = file.getOriginalFilename();
            String fileType = getFileExtension(originalFileName);
            long fileSize = file.getSize();

            String uuid = UUID.randomUUID().toString().replace("-", "");
            String newFileName = uuid + "_" + originalFileName;

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String datePath = sdf.format(new Date());

            String uploadPath = System.getProperty("user.dir") + File.separator + UPLOAD_DIR + File.separator + datePath;
            File dir = new File(uploadPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fullPath = uploadPath + File.separator + newFileName;
            File destFile = new File(fullPath);
            file.transferTo(destFile);

            TeachingMaterial material = new TeachingMaterial();
            material.setCourseId(courseId);
            material.setTeacherId(teacherId);
            material.setTitle(title != null && !title.isEmpty() ? title : originalFileName);
            material.setDescription(description);
            material.setFilePath(fullPath);
            material.setFileName(originalFileName);
            material.setFileSize(fileSize);
            material.setFileType(fileType);
            material.setDownloadCount(0);
            material.setStatus(1);
            material.setCreateTime(new Date());
            material.setUpdateTime(new Date());

            teachingMaterialMapper.insertSelective(material);

            logger.info("文件上传成功：courseId=" + courseId + ", teacherId=" + teacherId + ", fileName=" + originalFileName);

            return material;

        } catch (IOException e) {
            logger.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }
    }

    @Override
    public boolean deleteFile(Integer materialId) {
        TeachingMaterial material = teachingMaterialMapper.selectByPrimaryKey(materialId);
        if (material == null) {
            return false;
        }

        try {
            File file = new File(material.getFilePath());
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            logger.warn("删除物理文件失败：" + material.getFilePath(), e);
        }

        return teachingMaterialMapper.deleteByPrimaryKey(materialId) > 0;
    }

    @Override
    public boolean incrementDownloadCount(Integer materialId) {
        return teachingMaterialMapper.incrementDownloadCount(materialId) > 0;
    }

    @Override
    public boolean updateStatus(Integer materialId, Integer status) {
        return teachingMaterialMapper.updateStatus(materialId, status) > 0;
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "unknown";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}
