<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>帖子详情 - 教师端</title>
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
        .post-detail {
            padding: 20px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .post-detail.is-top {
            background-color: #fff9e6;
            border-color: #f4d03f;
        }
        .post-header {
            padding-bottom: 15px;
            border-bottom: 1px solid #eee;
        }
        .post-header h3 {
            margin-top: 0;
            color: #333;
        }
        .post-header.is-top h3::before {
            content: '置顶';
            display: inline-block;
            background-color: #e74c3c;
            color: white;
            padding: 2px 8px;
            border-radius: 3px;
            font-size: 12px;
            margin-right: 10px;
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
        .user-avatar {
            width: 48px;
            height: 48px;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            text-align: center;
            line-height: 48px;
            font-weight: bold;
            font-size: 18px;
            display: inline-block;
            margin-right: 15px;
        }
        .post-content {
            padding: 20px 0;
            color: #333;
            line-height: 1.8;
            font-size: 15px;
        }
        .reply-section {
            margin-top: 30px;
        }
        .reply-section h4 {
            color: #11998e;
            border-bottom: 2px solid #11998e;
            padding-bottom: 10px;
            margin-bottom: 20px;
        }
        .reply-card {
            padding: 15px;
            border: 1px solid #e0e0e0;
            border-radius: 8px;
            margin-bottom: 15px;
        }
        .reply-header {
            padding-bottom: 10px;
            border-bottom: 1px dashed #eee;
        }
        .reply-avatar {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            text-align: center;
            line-height: 36px;
            font-weight: bold;
            display: inline-block;
            margin-right: 10px;
        }
        .reply-content {
            padding: 10px 0;
            color: #333;
            line-height: 1.6;
        }
        .reply-meta {
            font-size: 12px;
            color: #999;
        }
        .reply-form {
            padding: 20px;
            background: #f8f9fa;
            border-radius: 10px;
            margin-top: 20px;
        }
        .btn-reply {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            border: none;
            color: white;
        }
        .btn-reply:hover {
            color: white;
            opacity: 0.9;
        }
        .btn-back {
            background: linear-gradient(135deg, #95a5a6 0%, #7f8c8d 100%);
            border: none;
            color: white;
        }
        .btn-back:hover {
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
        .no-replies {
            text-align: center;
            padding: 30px;
            color: #999;
        }
        .no-replies .glyphicon {
            font-size: 48px;
            margin-bottom: 15px;
            color: #ddd;
        }
        .reply-input {
            border: 1px solid #ddd;
            border-radius: 5px;
            padding: 10px;
            width: 100%;
            min-height: 80px;
            resize: vertical;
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
        <div class="main-content">
            <div class="page-header">
                <h3>
                    <span class="glyphicon glyphicon-comments"></span> 帖子详情
                    <div class="action-buttons" style="display: inline; float: right;">
                        <button type="button" class="btn btn-back" onclick="goBack()">
                            <span class="glyphicon glyphicon-arrow-left"></span> 返回
                        </button>
                    </div>
                </h3>
            </div>

            <div class="post-detail ${post.isTop == 1 ? 'is-top' : ''}">
                <div class="post-header ${post.isTop == 1 ? 'is-top' : ''}">
                    <div class="row">
                        <div class="col-md-1">
                            <div class="user-avatar">
                                <c:set var="postUserName" value="${post.user.realName != null ? post.user.realName : post.user.username}" />
                                ${postUserName.substring(0, 1)}
                            </div>
                        </div>
                        <div class="col-md-11">
                            <h3>${post.title}</h3>
                            <div class="post-meta">
                                <span><span class="glyphicon glyphicon-user"></span> ${postUserName}</span>
                                <span><span class="glyphicon glyphicon-time"></span> ${post.createTime}</span>
                                <span><span class="glyphicon glyphicon-eye-open"></span> ${post.viewCount} 浏览</span>
                                <span><span class="glyphicon glyphicon-comment"></span> ${post.replyCount} 回复</span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="post-content">
                    ${post.content}
                </div>
            </div>

            <div class="reply-section">
                <h4><span class="glyphicon glyphicon-comment"></span> 回复列表 (${replies.size()})</h4>

                <c:if test="${empty replies}">
                    <div class="no-replies">
                        <span class="glyphicon glyphicon-comment"></span>
                        <h4>暂无回复</h4>
                        <p>成为第一个回复的人吧！</p>
                    </div>
                </c:if>

                <c:if test="${not empty replies}">
                    <c:forEach items="${replies}" var="reply">
                        <div class="reply-card">
                            <div class="reply-header">
                                <div class="row">
                                    <div class="col-md-1">
                                        <div class="reply-avatar">
                                            <c:set var="replyUserName" value="${reply.user.realName != null ? reply.user.realName : reply.user.username}" />
                                            ${replyUserName.substring(0, 1)}
                                        </div>
                                    </div>
                                    <div class="col-md-9">
                                        <strong>${replyUserName}</strong>
                                        <span class="reply-meta" style="margin-left: 15px;">
                                            <span class="glyphicon glyphicon-time"></span> ${reply.createTime}
                                        </span>
                                    </div>
                                    <div class="col-md-2 text-right">
                                        <button type="button" class="btn btn-xs btn-delete" onclick="deleteReply(${reply.replyId})">
                                            <span class="glyphicon glyphicon-trash"></span> 删除
                                        </button>
                                    </div>
                                </div>
                            </div>
                            <div class="reply-content">
                                ${reply.content}
                            </div>
                        </div>
                    </c:forEach>
                </c:if>

                <div class="reply-form">
                    <h5><span class="glyphicon glyphicon-edit"></span> 发表回复</h5>
                    <form id="replyForm" enctype="multipart/form-data">
                        <input type="hidden" name="postId" value="${post.postId}">
                        <div class="form-group">
                            <textarea class="reply-input" name="content" placeholder="请输入回复内容..."></textarea>
                        </div>
                        <div class="form-group">
                            <label style="font-weight: normal;">附件（可选）</label>
                            <input type="file" name="attachments" multiple accept=".doc,.docx,.pdf,.xls,.xlsx,.ppt,.pptx,.zip,.rar,.jpg,.jpeg,.png,.gif">
                        </div>
                        <div class="text-right">
                            <button type="button" class="btn btn-reply" onclick="submitReply()">
                                <span class="glyphicon glyphicon-send"></span> 发表回复
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
    <script>
        function goBack() {
            window.history.back();
        }

        function deleteReply(replyId) {
            if (confirm('确定要删除该回复吗？')) {
                $.ajax({
                    url: '<c:url value="/teacher/discussion/reply/delete"/>',
                    type: 'POST',
                    data: { replyId: replyId },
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

        function submitReply() {
            var content = $('textarea[name="content"]').val().trim();

            if (!content) {
                alert('请输入回复内容');
                return;
            }

            var formData = new FormData($('#replyForm')[0]);

            $.ajax({
                url: '<c:url value="/teacher/discussion/reply/create"/>',
                type: 'POST',
                data: formData,
                processData: false,
                contentType: false,
                success: function(result) {
                    if (result.success) {
                        alert('回复成功！');
                        location.reload();
                    } else {
                        alert('回复失败：' + result.message);
                    }
                },
                error: function() {
                    alert('回复失败，请稍后重试');
                }
            });
        }
    </script>
</body>
</html>
