<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>教学文件管理 - 教师端</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/css/bootstrap-theme.min.css" rel="stylesheet">
    <style>
        body {
            padding-top: 70px;
            background-color: #f5f5f5;
        }
        .navbar {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            border: none;
        }
        .navbar .navbar-brand, .navbar .nav > li > a {
            color: white !important;
        }
        .navbar .nav > li > a:hover, .navbar .nav > li > a:focus {
            background-color: rgba(255,255,255,0.2) !important;
        }
        .sidebar {
            background: white;
            border-radius: 5px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            padding: 15px;
        }
        .sidebar h4 {
            color: #11998e;
            border-bottom: 2px solid #11998e;
            padding-bottom: 10px;
            margin-top: 0;
        }
        .sidebar .list-group-item {
            border: none;
            padding: 12px 15px;
            cursor: pointer;
            transition: all 0.3s;
        }
        .sidebar .list-group-item:hover {
            background-color: #e8f8f5;
            color: #11998e;
            border-radius: 5px;
        }
        .sidebar .list-group-item.active {
            background-color: #11998e;
            color: white;
            border-radius: 5px;
        }
        .main-content {
            background: white;
            border-radius: 5px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            padding: 20px;
            min-height: 500px;
        }
        .page-header {
            margin-top: 0;
            border-bottom: 2px solid #11998e;
            padding-bottom: 10px;
        }
        .page-header h3 {
            color: #11998e;
            margin: 0;
        }
        .upload-box {
            padding: 30px;
            background: #f8f9fa;
            border: 2px dashed #11998e;
            border-radius: 10px;
            margin-bottom: 20px;
            text-align: center;
            cursor: pointer;
            transition: all 0.3s;
        }
        .upload-box:hover {
            background: #e8f8f5;
            border-color: #38ef7d;
        }
        .upload-box.dragover {
            background: #d4edda;
            border-color: #28a745;
        }
        .file-item {
            padding: 15px;
            border: 1px solid #e0e0e0;
            border-radius: 8px;
            margin-bottom: 10px;
            transition: all 0.3s;
        }
        .file-item:hover {
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .file-icon {
            font-size: 40px;
            color: #11998e;
        }
        .file-info h5 {
            margin: 0 0 5px 0;
            color: #333;
        }
        .file-info p {
            margin: 0;
            color: #666;
            font-size: 12px;
        }
        .btn-upload {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            border: none;
            color: white;
        }
        .btn-upload:hover {
            color: white;
            opacity: 0.9;
        }
        .file-type-doc { color: #4285f4; }
        .file-type-pdf { color: #ea4335; }
        .file-type-xls { color: #34a853; }
        .file-type-ppt { color: #ff9800; }
        .file-type-img { color: #9c27b0; }
        .file-type-zip { color: #607d8b; }
        .file-type-other { color: #78909c; }
        .modal-content {
            border-radius: 10px;
        }
        .modal-header {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            color: white;
            border-radius: 10px 10px 0 0;
        }
        .modal-header .close {
            color: white;
            opacity: 0.8;
        }
        .progress {
            margin-bottom: 0;
        }
        .progress-bar {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
        }
        .empty-state {
            text-align: center;
            padding: 50px;
            color: #999;
        }
        .empty-state .glyphicon {
            font-size: 64px;
            margin-bottom: 20px;
            color: #ddd;
        }
    </style>
</head>
<body>
    <nav class="navbar navbar-fixed-top">
        <div class="container">
            <div class="navbar-header">
                <button type="button" class="navbar-toggle collapsed" data-toggle="collapse" data-target="#navbar">
                    <span class="icon-bar"></span>
                    <span class="icon-bar"></span>
                    <span class="icon-bar"></span>
                </button>
                <a class="navbar-brand" href="<c:url value='/index'/>">
                    <span class="glyphicon glyphicon-education"></span> 高校教学管理系统
                </a>
            </div>
            <div id="navbar" class="collapse navbar-collapse">
                <ul class="nav navbar-nav navbar-right">
                    <li><a href="#"><span class="glyphicon glyphicon-user"></span> 欢迎，<sec:authentication property="principal.username"/></a></li>
                    <li><a href="<c:url value='/logout'/>"><span class="glyphicon glyphicon-log-out"></span> 退出登录</a></li>
                </ul>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="row">
            <div class="col-md-3">
                <div class="sidebar">
                    <h4><span class="glyphicon glyphicon-list-alt"></span> 功能菜单</h4>
                    <div class="list-group">
                        <a href="<c:url value='/index'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-home"></span> 首页
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-bullhorn"></span> 课程通知
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-list"></span> 成绩管理
                        </a>
                        <a href="<c:url value='/teacher/material/list'/>" class="list-group-item active">
                            <span class="glyphicon glyphicon-file"></span> 教学文件管理
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-user"></span> 选课学生名单
                        </a>
                    </div>
                </div>
            </div>
            
            <div class="col-md-9">
                <div class="main-content">
                    <div class="page-header">
                        <h3>
                            <span class="glyphicon glyphicon-file"></span> 教学文件管理
                            <button type="button" class="btn btn-primary btn-upload pull-right" data-toggle="modal" data-target="#uploadModal">
                                <span class="glyphicon glyphicon-plus"></span> 上传文件
                            </button>
                        </h3>
                    </div>
                    
                    <c:if test="${empty materials}">
                        <div class="empty-state">
                            <span class="glyphicon glyphicon-file"></span>
                            <h4>暂无教学文件</h4>
                            <p>点击上方"上传文件"按钮添加您的教学资料</p>
                        </div>
                    </c:if>
                    
                    <c:if test="${not empty materials}">
                        <c:forEach items="${materials}" var="material">
                            <div class="file-item">
                                <div class="row">
                                    <div class="col-md-1 text-center">
                                        <span class="glyphicon glyphicon-file file-icon ${getFileIconClass(material.fileType)}"></span>
                                    </div>
                                    <div class="col-md-6 file-info">
                                        <h5>${material.title}</h5>
                                        <p>
                                            <span class="glyphicon glyphicon-book"></span> 课程：${material.course.courseName}
                                            <span class="glyphicon glyphicon-calendar" style="margin-left: 15px;"></span> 上传时间：${material.createTime}
                                        </p>
                                        <p>
                                            <span class="glyphicon glyphicon-download"></span> 下载次数：${material.downloadCount}
                                            <span class="glyphicon glyphicon-hdd" style="margin-left: 15px;"></span> 文件大小：${formatFileSize(material.fileSize)}
                                        </p>
                                        <c:if test="${not empty material.description}">
                                            <p style="margin-top: 5px;">
                                                <span class="glyphicon glyphicon-info-sign"></span> 描述：${material.description}
                                            </p>
                                        </c:if>
                                    </div>
                                    <div class="col-md-5 text-right">
                                        <a href="<c:url value='/teacher/material/download/${material.materialId}'/>" 
                                           class="btn btn-success btn-sm" title="下载">
                                            <span class="glyphicon glyphicon-download"></span> 下载
                                        </a>
                                        <button type="button" class="btn btn-danger btn-sm" 
                                                onclick="deleteMaterial(${material.materialId}, '${material.title}')" title="删除">
                                            <span class="glyphicon glyphicon-trash"></span> 删除
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </c:if>
                </div>
            </div>
        </div>
    </div>

    <!-- 上传文件模态框 -->
    <div class="modal fade" id="uploadModal" tabindex="-1" role="dialog">
        <div class="modal-dialog" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <button type="button" class="close" data-dismiss="modal">
                        <span>&times;</span>
                    </button>
                    <h4 class="modal-title">
                        <span class="glyphicon glyphicon-cloud-upload"></span> 上传教学文件
                    </h4>
                </div>
                <div class="modal-body">
                    <form id="uploadForm" enctype="multipart/form-data">
                        <div class="form-group">
                            <label for="courseId">选择课程 <span class="text-danger">*</span></label>
                            <select class="form-control" id="courseId" name="courseId" required>
                                <option value="">请选择课程</option>
                                <c:forEach items="${courses}" var="course">
                                    <option value="${course.courseId}">${course.courseName} (${course.courseCode})</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label for="title">文件标题 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="title" name="title" 
                                   placeholder="请输入文件标题，不填则使用原文件名">
                        </div>
                        <div class="form-group">
                            <label for="description">文件描述</label>
                            <textarea class="form-control" id="description" name="description" rows="2"
                                      placeholder="请输入文件描述（可选）"></textarea>
                        </div>
                        <div class="form-group">
                            <label>选择文件 <span class="text-danger">*</span></label>
                            <div class="upload-box" id="dropZone">
                                <span class="glyphicon glyphicon-cloud-upload" style="font-size: 48px; color: #11998e;"></span>
                                <p style="margin-top: 15px;">拖拽文件到此处，或点击选择文件</p>
                                <input type="file" id="fileInput" name="file" style="display: none;" accept=".doc,.docx,.pdf,.xls,.xlsx,.ppt,.pptx,.zip,.rar,.jpg,.png,.gif">
                                <button type="button" class="btn btn-default" onclick="document.getElementById('fileInput').click()">
                                    <span class="glyphicon glyphicon-folder-open"></span> 选择文件
                                </button>
                            </div>
                            <div id="filePreview" style="display: none; margin-top: 10px;">
                                <div class="alert alert-info">
                                    <span class="glyphicon glyphicon-file"></span> 
                                    <span id="selectedFileName"></span>
                                    <span style="float: right;">
                                        <span id="selectedFileSize"></span>
                                        <button type="button" class="btn btn-link btn-sm" onclick="clearFile()">
                                            <span class="glyphicon glyphicon-remove"></span>
                                        </button>
                                    </span>
                                </div>
                            </div>
                        </div>
                        <div id="uploadProgress" style="display: none;">
                            <div class="progress">
                                <div class="progress-bar progress-bar-striped active" role="progressbar" style="width: 0%">
                                    0%
                                </div>
                            </div>
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-default" data-dismiss="modal">取消</button>
                    <button type="button" class="btn btn-primary btn-upload" id="uploadBtn" onclick="uploadFile()">
                        <span class="glyphicon glyphicon-cloud-upload"></span> 上传
                    </button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
    <script>
        function getFileIconClass(fileType) {
            if (!fileType) return 'file-type-other';
            var type = fileType.toLowerCase();
            if (type === 'doc' || type === 'docx') return 'file-type-doc';
            if (type === 'pdf') return 'file-type-pdf';
            if (type === 'xls' || type === 'xlsx') return 'file-type-xls';
            if (type === 'ppt' || type === 'pptx') return 'file-type-ppt';
            if (type === 'jpg' || type === 'png' || type === 'gif' || type === 'jpeg') return 'file-type-img';
            if (type === 'zip' || type === 'rar') return 'file-type-zip';
            return 'file-type-other';
        }

        function formatFileSize(bytes) {
            if (bytes == 0) return '0 B';
            var k = 1024;
            var sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
            var i = Math.floor(Math.log(bytes) / Math.log(k));
            return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
        }

        function deleteMaterial(materialId, title) {
            if (confirm('确定要删除文件 "' + title + '" 吗？此操作不可恢复。')) {
                $.ajax({
                    url: '<c:url value="/teacher/material/delete"/>',
                    type: 'POST',
                    data: { materialId: materialId },
                    success: function(result) {
                        if (result.success) {
                            alert('删除成功！');
                            location.reload();
                        } else {
                            alert('删除失败：' + result.message);
                        }
                    },
                    error: function() {
                        alert('删除失败，请稍后重试');
                    }
                });
            }
        }

        var dropZone = document.getElementById('dropZone');
        var fileInput = document.getElementById('fileInput');

        dropZone.addEventListener('click', function() {
            fileInput.click();
        });

        dropZone.addEventListener('dragover', function(e) {
            e.preventDefault();
            dropZone.classList.add('dragover');
        });

        dropZone.addEventListener('dragleave', function() {
            dropZone.classList.remove('dragover');
        });

        dropZone.addEventListener('drop', function(e) {
            e.preventDefault();
            dropZone.classList.remove('dragover');
            var files = e.dataTransfer.files;
            if (files.length > 0) {
                handleFileSelect(files[0]);
            }
        });

        fileInput.addEventListener('change', function() {
            if (this.files.length > 0) {
                handleFileSelect(this.files[0]);
            }
        });

        function handleFileSelect(file) {
            document.getElementById('selectedFileName').textContent = file.name;
            document.getElementById('selectedFileSize').textContent = formatFileSize(file.size);
            document.getElementById('filePreview').style.display = 'block';
        }

        function clearFile() {
            document.getElementById('fileInput').value = '';
            document.getElementById('filePreview').style.display = 'none';
        }

        function uploadFile() {
            var formData = new FormData();
            formData.append('courseId', document.getElementById('courseId').value);
            formData.append('title', document.getElementById('title').value);
            formData.append('description', document.getElementById('description').value);
            formData.append('file', document.getElementById('fileInput').files[0]);

            if (!document.getElementById('courseId').value) {
                alert('请选择课程');
                return;
            }

            if (!document.getElementById('fileInput').files[0]) {
                alert('请选择要上传的文件');
                return;
            }

            document.getElementById('uploadProgress').style.display = 'block';
            document.getElementById('uploadBtn').disabled = true;

            $.ajax({
                url: '<c:url value="/teacher/material/upload"/>',
                type: 'POST',
                data: formData,
                processData: false,
                contentType: false,
                xhr: function() {
                    var xhr = new XMLHttpRequest();
                    xhr.upload.addEventListener('progress', function(e) {
                        if (e.lengthComputable) {
                            var percent = Math.round((e.loaded / e.total) * 100);
                            $('.progress-bar').css('width', percent + '%').text(percent + '%');
                        }
                    });
                    return xhr;
                },
                success: function(result) {
                    document.getElementById('uploadProgress').style.display = 'none';
                    document.getElementById('uploadBtn').disabled = false;
                    
                    if (result.success) {
                        alert('上传成功！');
                        $('#uploadModal').modal('hide');
                        location.reload();
                    } else {
                        alert('上传失败：' + result.message);
                    }
                },
                error: function() {
                    document.getElementById('uploadProgress').style.display = 'none';
                    document.getElementById('uploadBtn').disabled = false;
                    alert('上传失败，请稍后重试');
                }
            });
        }

        $('#uploadModal').on('hidden.bs.modal', function() {
            clearFile();
            document.getElementById('uploadForm').reset();
            document.getElementById('uploadProgress').style.display = 'none';
            $('.progress-bar').css('width', '0%').text('0%');
        });
    </script>
</body>
</html>
