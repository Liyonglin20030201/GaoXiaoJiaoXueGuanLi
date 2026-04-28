<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>课程讨论区 - 教师端</title>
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
        .post-card {
            padding: 20px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
            margin-bottom: 15px;
            cursor: pointer;
            transition: all 0.3s;
        }
        .post-card:hover {
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
            border-color: #11998e;
        }
        .post-card.is-top {
            background-color: #fff9e6;
            border-color: #f4d03f;
        }
        .post-card h4 {
            margin-top: 0;
            color: #333;
        }
        .post-card.is-top h4::before {
            content: '置顶';
            display: inline-block;
            background-color: #e74c3c;
            color: white;
            padding: 2px 8px;
            border-radius: 3px;
            font-size: 12px;
            margin-right: 10px;
        }
        .post-card p {
            color: #666;
            margin: 5px 0;
        }
        .post-meta {
            font-size: 12px;
            color: #999;
            margin-top: 10px;
        }
        .post-meta span {
            margin-right: 15px;
        }
        .post-meta .glyphicon {
            margin-right: 3px;
        }
        .btn-create {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            border: none;
            color: white;
        }
        .btn-create:hover {
            color: white;
            opacity: 0.9;
        }
        .btn-top {
            background: linear-gradient(135deg, #f39c12 0%, #e74c3c 100%);
            border: none;
            color: white;
        }
        .btn-top:hover {
            color: white;
            opacity: 0.9;
        }
        .btn-delete {
            background: linear-gradient(135deg, #95a5a6 0%, #7f8c8d 100%);
            border: none;
            color: white;
        }
        .btn-delete:hover {
            color: white;
            opacity: 0.9;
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
        .stats-box {
            background: linear-gradient(135deg, #e8f8f5 0%, #d1f2eb 100%);
            padding: 15px;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .stats-box .stat-item {
            text-align: center;
            padding: 10px;
        }
        .stats-box .stat-value {
            font-size: 24px;
            font-weight: bold;
            color: #11998e;
        }
        .stats-box .stat-label {
            font-size: 12px;
            color: #666;
            margin-top: 5px;
        }
        .user-avatar {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            text-align: center;
            line-height: 40px;
            font-weight: bold;
            display: inline-block;
            margin-right: 10px;
        }
        .post-content-preview {
            color: #666;
            font-size: 14px;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            margin-top: 10px;
        }
        .action-buttons {
            text-align: right;
            margin-top: 10px;
        }
        .action-buttons .btn {
            margin-left: 5px;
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
                        <a href="<c:url value='/teacher/material/list'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-file"></span> 教学文件管理
                        </a>
                        <a href="#" class="list-group-item active">
                            <span class="glyphicon glyphicon-comments"></span> 在线答疑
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
                            <span class="glyphicon glyphicon-comments"></span> 课程讨论区
                            <button type="button" class="btn btn-primary btn-create pull-right" data-toggle="modal" data-target="#createPostModal">
                                <span class="glyphicon glyphicon-plus"></span> 发起讨论
                            </button>
                        </h3>
                    </div>

                    <div class="stats-box">
                        <div class="row">
                            <div class="col-md-4 stat-item">
                                <div class="stat-value">${stats.totalPosts}</div>
                                <div class="stat-label">帖子总数</div>
                            </div>
                            <div class="col-md-4 stat-item">
                                <div class="stat-value">${stats.totalReplies}</div>
                                <div class="stat-label">回复总数</div>
                            </div>
                            <div class="col-md-4 stat-item">
                                <div class="stat-value">${stats.topPosts}</div>
                                <div class="stat-label">置顶帖</div>
                            </div>
                        </div>
                    </div>

                    <c:if test="${empty posts}">
                        <div class="empty-state">
                            <span class="glyphicon glyphicon-comments"></span>
                            <h4>暂无讨论帖</h4>
                            <p>成为第一个发起讨论的人吧！</p>
                            <button type="button" class="btn btn-primary btn-create" style="margin-top: 15px;" data-toggle="modal" data-target="#createPostModal">
                                <span class="glyphicon glyphicon-plus"></span> 发起讨论
                            </button>
                        </div>
                    </c:if>

                    <c:if test="${not empty posts}">
                        <c:forEach items="${posts}" var="post">
                            <div class="post-card ${post.isTop == 1 ? 'is-top' : ''}">
                                <div class="row">
                                    <div class="col-md-1">
                                        <div class="user-avatar">
                                            <c:set var="userName" value="${post.user.realName != null ? post.user.realName : post.user.username}" />
                                            ${userName.substring(0, 1)}
                                        </div>
                                    </div>
                                    <div class="col-md-8">
                                        <h4 onclick="viewPost(${post.postId})">${post.title}</h4>
                                        <div class="post-content-preview">${post.content}</div>
                                        <div class="post-meta">
                                            <span><span class="glyphicon glyphicon-user"></span> ${userName}</span>
                                            <span><span class="glyphicon glyphicon-time"></span> ${post.createTime}</span>
                                            <span><span class="glyphicon glyphicon-eye-open"></span> ${post.viewCount} 浏览</span>
                                            <span><span class="glyphicon glyphicon-comment"></span> ${post.replyCount} 回复</span>
                                        </div>
                                    </div>
                                    <div class="col-md-3 action-buttons">
                                        <button type="button" class="btn btn-sm btn-top" onclick="toggleTop(${post.postId}, ${post.isTop})">
                                            <c:choose>
                                                <c:when test="${post.isTop == 1}">
                                                    <span class="glyphicon glyphicon-arrow-down"></span> 取消置顶
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="glyphicon glyphicon-arrow-up"></span> 置顶
                                                </c:otherwise>
                                            </c:choose>
                                        </button>
                                        <button type="button" class="btn btn-sm btn-delete" onclick="deletePost(${post.postId}, '${post.title}')">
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

    <!-- 发起讨论模态框 -->
    <div class="modal fade" id="createPostModal" tabindex="-1" role="dialog">
        <div class="modal-dialog modal-lg" role="document">
            <div class="modal-content">
                <div class="modal-header">
                    <button type="button" class="close" data-dismiss="modal">
                        <span>&times;</span>
                    </button>
                    <h4 class="modal-title">
                        <span class="glyphicon glyphicon-edit"></span> 发起讨论
                    </h4>
                </div>
                <div class="modal-body">
                    <form id="createPostForm" enctype="multipart/form-data">
                        <input type="hidden" name="courseId" value="${courseId}">
                        <div class="form-group">
                            <label for="title">讨论标题 <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="title" name="title" 
                                   placeholder="请输入讨论标题" maxlength="200">
                        </div>
                        <div class="form-group">
                            <label for="content">讨论内容 <span class="text-danger">*</span></label>
                            <textarea class="form-control" id="content" name="content" rows="6"
                                      placeholder="请输入讨论内容"></textarea>
                        </div>
                        <div class="form-group">
                            <label>附件（可选）</label>
                            <div class="alert alert-info" style="font-size: 12px;">
                                <span class="glyphicon glyphicon-info-sign"></span> 
                                支持上传文档、图片、压缩包等格式，单个文件大小不超过10MB
                            </div>
                            <input type="file" name="attachments" multiple accept=".doc,.docx,.pdf,.xls,.xlsx,.ppt,.pptx,.zip,.rar,.jpg,.jpeg,.png,.gif">
                        </div>
                    </form>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-default" data-dismiss="modal">取消</button>
                    <button type="button" class="btn btn-primary btn-create" id="submitPostBtn" onclick="submitPost()">
                        <span class="glyphicon glyphicon-ok"></span> 发布
                    </button>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
    <script>
        function viewPost(postId) {
            window.location.href = '<c:url value="/teacher/discussion/post/"/>' + postId;
        }

        function toggleTop(postId, isTop) {
            var message = isTop == 1 ? '确定要取消置顶该帖子吗？' : '确定要置顶该帖子吗？';
            if (confirm(message)) {
                $.ajax({
                    url: '<c:url value="/teacher/discussion/post/top"/>',
                    type: 'POST',
                    data: { postId: postId },
                    success: function(result) {
                        if (result.success) {
                            alert('操作成功！');
                            location.reload();
                        } else {
                            alert('操作失败：' + result.message);
                        }
                    },
                    error: function() {
                        alert('操作失败，请稍后重试');
                    }
                });
            }
        }

        function deletePost(postId, title) {
            if (confirm('确定要删除帖子 "' + title + '" 吗？此操作不可恢复。')) {
                $.ajax({
                    url: '<c:url value="/teacher/discussion/post/delete"/>',
                    type: 'POST',
                    data: { postId: postId },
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

        function submitPost() {
            var title = $('#title').val().trim();
            var content = $('#content').val().trim();

            if (!title) {
                alert('请输入讨论标题');
                return;
            }

            if (!content) {
                alert('请输入讨论内容');
                return;
            }

            var submitBtn = $('#submitPostBtn');
            submitBtn.prop('disabled', true).html('<span class="glyphicon glyphicon-refresh glyphicon-spin"></span> 发布中...');

            var formData = new FormData($('#createPostForm')[0]);

            $.ajax({
                url: '<c:url value="/teacher/discussion/post/create"/>',
                type: 'POST',
                data: formData,
                processData: false,
                contentType: false,
                success: function(result) {
                    submitBtn.prop('disabled', false).html('<span class="glyphicon glyphicon-ok"></span> 发布');
                    
                    if (result.success) {
                        alert('发布成功！');
                        $('#createPostModal').modal('hide');
                        location.reload();
                    } else {
                        alert('发布失败：' + result.message);
                    }
                },
                error: function() {
                    submitBtn.prop('disabled', false).html('<span class="glyphicon glyphicon-ok"></span> 发布');
                    alert('发布失败，请稍后重试');
                }
            });
        }

        $('#createPostModal').on('hidden.bs.modal', function() {
            $('#createPostForm')[0].reset();
        });
    </script>
</body>
</html>
