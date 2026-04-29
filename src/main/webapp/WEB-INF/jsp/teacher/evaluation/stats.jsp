<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>评教统计 - 教师端</title>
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
        .stats-card {
            padding: 25px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
            margin-bottom: 20px;
            text-align: center;
        }
        .stats-card:hover {
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
        }
        .stats-icon {
            font-size: 48px;
            color: #11998e;
            margin-bottom: 15px;
        }
        .stats-value {
            font-size: 36px;
            font-weight: bold;
            color: #11998e;
        }
        .stats-label {
            font-size: 14px;
            color: #666;
            margin-top: 10px;
        }
        .average-score-badge {
            display: inline-block;
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            color: white;
            padding: 20px 40px;
            border-radius: 15px;
            font-size: 48px;
            font-weight: bold;
            margin: 20px 0;
        }
        .average-score-label {
            font-size: 18px;
            color: #666;
        }
        .info-section {
            background: linear-gradient(135deg, #e8f8f5 0%, #d1f2eb 100%);
            padding: 20px;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .info-section h4 {
            color: #11998e;
            margin-top: 0;
            margin-bottom: 15px;
        }
        .info-section p {
            color: #666;
            margin: 8px 0;
        }
        .no-data {
            text-align: center;
            padding: 50px;
            color: #999;
        }
        .no-data .glyphicon {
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
                        <a href="<c:url value='/teacher/material/list'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-file"></span> 教学文件管理
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-comments"></span> 在线答疑
                        </a>
                        <a href="#" class="list-group-item active">
                            <span class="glyphicon glyphicon-stats"></span> 评教统计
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
                        <h3><span class="glyphicon glyphicon-stats"></span> 学生评教统计</h3>
                    </div>

                    <c:choose>
                        <c:when test="${empty stats or stats.totalEvaluations == 0}">
                            <div class="no-data">
                                <span class="glyphicon glyphicon-stats"></span>
                                <h4>暂无评教数据</h4>
                                <p>目前还没有学生对您的课程进行评教</p>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="info-section">
                                <h4><span class="glyphicon glyphicon-info-sign"></span> 评教统计概览</h4>
                                <div class="row">
                                    <div class="col-md-12 text-center">
                                        <div class="average-score-badge">
                                            ${stats.averageScore}
                                        </div>
                                        <div class="average-score-label">综合平均评分（满分100分）</div>
                                    </div>
                                </div>
                            </div>

                            <div class="row">
                                <div class="col-md-6">
                                    <div class="stats-card">
                                        <div class="stats-icon">
                                            <span class="glyphicon glyphicon-education"></span>
                                        </div>
                                        <div class="stats-value">${stats.totalEvaluations}</div>
                                        <div class="stats-label">已完成评教人数</div>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <div class="stats-card">
                                        <div class="stats-icon">
                                            <span class="glyphicon glyphicon-star"></span>
                                        </div>
                                        <div class="stats-value">${stats.averageScore}</div>
                                        <div class="stats-label">综合平均评分</div>
                                    </div>
                                </div>
                            </div>

                            <div class="info-section">
                                <h4><span class="glyphicon glyphicon-lightbulb"></span> 评教说明</h4>
                                <p><span class="glyphicon glyphicon-info-sign"></span> 学生评教是匿名进行的，旨在帮助教师了解教学效果，改进教学方法。</p>
                                <p><span class="glyphicon glyphicon-info-sign"></span> 评教维度包括：教学态度、授课内容、教学方法、师生互动、作业批改、综合评价等。</p>
                                <p><span class="glyphicon glyphicon-info-sign"></span> 评分范围为0-100分，分数越高表示学生对教学效果越满意。</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
</body>
</html>
