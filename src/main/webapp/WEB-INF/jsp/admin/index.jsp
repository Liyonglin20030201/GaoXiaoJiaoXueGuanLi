<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>高校教学管理系统 - 管理员端</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/css/bootstrap-theme.min.css" rel="stylesheet">
    <style>
        body {
            padding-top: 70px;
            background-color: #f5f5f5;
        }
        .navbar {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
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
            color: #f5576c;
            border-bottom: 2px solid #f5576c;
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
            background-color: #fce4ec;
            color: #f5576c;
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
            border-bottom: 2px solid #f5576c;
            padding-bottom: 10px;
        }
        .page-header h3 {
            color: #f5576c;
            margin: 0;
        }
        .welcome-card {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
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
        .stat-card.purple { background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%); }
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
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-building"></span> 院系专业管理
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-book"></span> 课程信息管理
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-user"></span> 学生账号管理
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-briefcase"></span> 教师账号管理
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-stats"></span> 数据统计分析
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-hdd"></span> 数据备份恢复
                        </a>
                        <a href="#" class="list-group-item">
                            <span class="glyphicon glyphicon-list"></span> 操作日志查看
                        </a>
                    </div>
                </div>
            </div>
            
            <div class="col-md-9">
                <div class="main-content">
                    <div class="welcome-card">
                        <h2>欢迎使用高校教学管理系统</h2>
                        <p>您好，管理员<sec:authentication property="principal.username"/>，今天是 <%=new java.text.SimpleDateFormat("yyyy年MM月dd日 E").format(new java.util.Date())%></p>
                    </div>
                    
                    <div class="page-header">
                        <h3><span class="glyphicon glyphicon-dashboard"></span> 数据概览</h3>
                    </div>
                    
                    <div class="row">
                        <div class="col-md-3">
                            <div class="stat-card purple">
                                <span class="glyphicon glyphicon-education" style="font-size: 30px;"></span>
                                <h1>12</h1>
                                <p>院系数量</p>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-card blue">
                                <span class="glyphicon glyphicon-book" style="font-size: 30px;"></span>
                                <h1>156</h1>
                                <p>课程数量</p>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-card green">
                                <span class="glyphicon glyphicon-user" style="font-size: 30px;"></span>
                                <h1>2350</h1>
                                <p>学生人数</p>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-card orange">
                                <span class="glyphicon glyphicon-briefcase" style="font-size: 30px;"></span>
                                <h1>286</h1>
                                <p>教师人数</p>
                            </div>
                        </div>
                    </div>
                    
                    <div class="page-header" style="margin-top: 30px;">
                        <h3><span class="glyphicon glyphicon-info-sign"></span> 系统公告</h3>
                    </div>
                    
                    <div class="alert alert-info">
                        <strong><span class="glyphicon glyphicon-bullhorn"></span> 通知：</strong>
                        系统将于本周六凌晨进行例行维护，预计维护时间为2小时，请各位用户提前做好准备。
                    </div>
                    
                    <div class="alert alert-warning">
                        <strong><span class="glyphicon glyphicon-warning-sign"></span> 提醒：</strong>
                        请定期备份系统数据，避免数据丢失。
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
</body>
</html>
