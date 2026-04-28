<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>待评教课程 - 学生端</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/css/bootstrap-theme.min.css" rel="stylesheet">
    <style>
        body {
            padding-top: 70px;
            background-color: #f5f5f5;
        }
        .navbar {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
            color: #667eea;
            border-bottom: 2px solid #667eea;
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
            background-color: #f0f3ff;
            color: #667eea;
            border-radius: 5px;
        }
        .sidebar .list-group-item.active {
            background-color: #667eea;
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
            border-bottom: 2px solid #667eea;
            padding-bottom: 10px;
        }
        .page-header h3 {
            color: #667eea;
            margin: 0;
        }
        .evaluation-card {
            padding: 20px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
            margin-bottom: 15px;
            transition: all 0.3s;
        }
        .evaluation-card:hover {
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
            border-color: #667eea;
        }
        .evaluation-card h4 {
            color: #333;
            margin-top: 0;
        }
        .evaluation-card p {
            color: #666;
            margin: 5px 0;
        }
        .btn-evaluate {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            color: white;
        }
        .btn-evaluate:hover {
            color: white;
            opacity: 0.9;
        }
        .badge-warning {
            background-color: #f39c12;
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
        .course-icon {
            font-size: 36px;
            color: #667eea;
            margin-right: 15px;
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
                        <a href="<c:url value='/student/course/list'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-book"></span> 在线选课
                        </a>
                        <a href="<c:url value='/student/course/selected'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-list"></span> 我的课程
                        </a>
                        <a href="<c:url value='/student/score/list'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-bar-chart"></span> 成绩查询
                        </a>
                        <a href="<c:url value='/student/material/list'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-file"></span> 教学资料
                        </a>
                        <a href="<c:url value='/student/evaluation/pending'/>" class="list-group-item active">
                            <span class="glyphicon glyphicon-pencil"></span> 在线评教
                            <c:if test="${pendingCount > 0}">
                                <span class="badge badge-warning pull-right">${pendingCount}</span>
                            </c:if>
                        </a>
                        <a href="<c:url value='/student/evaluation/completed'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-ok-circle"></span> 已完成评教
                        </a>
                        <a href="<c:url value='/student/progress'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-stats"></span> 学业进度
                        </a>
                    </div>
                </div>
            </div>
            
            <div class="col-md-9">
                <div class="main-content">
                    <div class="page-header">
                        <h3>
                            <span class="glyphicon glyphicon-pencil"></span> 待评教课程
                            <c:if test="${pendingCount > 0}">
                                <span class="badge badge-warning">${pendingCount} 门待评教</span>
                            </c:if>
                        </h3>
                    </div>
                    
                    <c:if test="${empty pendingEvaluations}">
                        <div class="empty-state">
                            <span class="glyphicon glyphicon-ok-circle"></span>
                            <h4>暂无待评教课程</h4>
                            <p>您已完成所有课程的评教，感谢您的参与！</p>
                            <a href="<c:url value='/student/evaluation/completed'/>" class="btn btn-primary" style="margin-top: 15px;">
                                <span class="glyphicon glyphicon-list"></span> 查看已完成评教
                            </a>
                        </div>
                    </c:if>
                    
                    <c:if test="${not empty pendingEvaluations}">
                        <c:forEach items="${pendingEvaluations}" var="evaluation">
                            <div class="evaluation-card">
                                <div class="row">
                                    <div class="col-md-1 text-center">
                                        <span class="glyphicon glyphicon-book course-icon"></span>
                                    </div>
                                    <div class="col-md-8">
                                        <h4>${evaluation.course.courseName}</h4>
                                        <p><span class="glyphicon glyphicon-barcode"></span> 课程代码：${evaluation.course.courseCode}</p>
                                        <p><span class="glyphicon glyphicon-user"></span> 授课教师：${evaluation.teacher.user.realName}
                                            <c:if test="${not empty evaluation.teacher.title}">
                                                （${evaluation.teacher.title}）
                                            </c:if>
                                        </p>
                                        <p><span class="glyphicon glyphicon-credit-card"></span> 学分：${evaluation.course.credits} 学分</p>
                                    </div>
                                    <div class="col-md-3 text-right">
                                        <a href="<c:url value='/student/evaluation/form/${evaluation.evaluationId}'/>" 
                                           class="btn btn-primary btn-evaluate">
                                            <span class="glyphicon glyphicon-edit"></span> 进行评教
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </c:if>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
</body>
</html>
