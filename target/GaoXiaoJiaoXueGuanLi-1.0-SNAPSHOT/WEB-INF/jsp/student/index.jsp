<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>高校教学管理系统 - 学生端</title>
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
        .navbar .nav > li > a:hover, .navbar .nav > li > a:focus,
        .navbar .nav > .active > a {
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
        .welcome-card {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 30px;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .welcome-card h2 {
            margin: 0 0 10px 0;
        }
        .stat-card {
            text-align: center;
            padding: 20px;
            border-radius: 10px;
            color: white;
            margin-bottom: 20px;
        }
        .stat-card.blue { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
        .stat-card.green { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }
        .stat-card.orange { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
        .stat-card h1 { font-size: 40px; margin: 10px 0; }
        .stat-card p { margin: 0; opacity: 0.9; }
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
                        <a href="<c:url value='/student/course/list'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-book"></span> 在线选课
                        </a>
                        <a href="<c:url value='/student/course/selected'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-calendar"></span> 我的课程
                        </a>
                        <a href="<c:url value='/student/schedule'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-time"></span> 课程表查询
                        </a>
                        <a href="<c:url value='/student/score/list'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-list"></span> 考试成绩
                        </a>
                    </div>
                </div>
            </div>
            
            <div class="col-md-9">
                <div class="main-content">
                    <div class="welcome-card">
                        <h2>欢迎使用高校教学管理系统</h2>
                        <p>您好，<sec:authentication property="principal.username"/>，今天是 <%=new java.text.SimpleDateFormat("yyyy年MM月dd日 E").format(new java.util.Date())%></p>
                    </div>
                    
                    <div class="page-header">
                        <h3><span class="glyphicon glyphicon-dashboard"></span> 数据概览</h3>
                    </div>
                    
                    <div class="row">
                        <div class="col-md-4">
                            <div class="stat-card blue">
                                <span class="glyphicon glyphicon-book" style="font-size: 30px;"></span>
                                <h1>5</h1>
                                <p>可选课程</p>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="stat-card green">
                                <span class="glyphicon glyphicon-ok-circle" style="font-size: 30px;"></span>
                                <h1>3</h1>
                                <p>已选课程</p>
                            </div>
                        </div>
                        <div class="col-md-4">
                            <div class="stat-card orange">
                                <span class="glyphicon glyphicon-tasks" style="font-size: 30px;"></span>
                                <h1>12</h1>
                                <p>已完成学分</p>
                            </div>
                        </div>
                    </div>
                    
                    <div class="page-header" style="margin-top: 30px;">
                        <h3><span class="glyphicon glyphicon-info-sign"></span> 系统公告</h3>
                    </div>
                    
                    <div class="alert alert-info">
                        <strong><span class="glyphicon glyphicon-bullhorn"></span> 通知：</strong>
                        本学期选课系统已开放，请同学们在规定时间内完成选课。如有问题，请联系教务处。
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
</body>
</html>
