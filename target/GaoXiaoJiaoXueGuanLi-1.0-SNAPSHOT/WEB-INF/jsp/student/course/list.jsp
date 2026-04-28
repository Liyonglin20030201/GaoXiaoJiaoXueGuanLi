<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>在线选课 - 学生端</title>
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
        .search-box {
            margin-bottom: 20px;
            padding: 15px;
            background: #f8f9fa;
            border-radius: 5px;
        }
        .course-card {
            border: 1px solid #e0e0e0;
            border-radius: 8px;
            padding: 15px;
            margin-bottom: 15px;
            transition: all 0.3s;
        }
        .course-card:hover {
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
            border-color: #667eea;
        }
        .course-card .course-title {
            font-size: 18px;
            font-weight: bold;
            color: #333;
            margin-bottom: 10px;
        }
        .course-card .course-info {
            color: #666;
            font-size: 13px;
            margin-bottom: 5px;
        }
        .course-card .course-info span {
            margin-right: 15px;
        }
        .course-card .btn-select {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            transition: all 0.3s;
        }
        .course-card .btn-select:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
        }
        .pagination-container {
            text-align: center;
            margin-top: 20px;
        }
        .pagination > li > a, .pagination > li > span {
            color: #667eea;
        }
        .pagination > .active > a, .pagination > .active > span {
            background-color: #667eea;
            border-color: #667eea;
        }
        .progress-bar-custom {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
                        <a href="<c:url value='/student/course/list'/>" class="list-group-item active">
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
                    <div class="page-header">
                        <h3><span class="glyphicon glyphicon-book"></span> 在线选课</h3>
                    </div>
                    
                    <div class="search-box">
                        <form class="form-inline" action="<c:url value='/student/course/list'/>" method="get">
                            <div class="form-group">
                                <label class="sr-only" for="keyword">关键词</label>
                                <div class="input-group">
                                    <span class="input-group-addon"><span class="glyphicon glyphicon-search"></span></span>
                                    <input type="text" class="form-control" id="keyword" name="keyword" 
                                           placeholder="请输入课程名称或代码" value="${keyword}">
                                </div>
                            </div>
                            <button type="submit" class="btn btn-primary">
                                <span class="glyphicon glyphicon-search"></span> 搜索
                            </button>
                            <a href="<c:url value='/student/course/list'/>" class="btn btn-default">
                                <span class="glyphicon glyphicon-refresh"></span> 重置
                            </a>
                        </form>
                    </div>
                    
                    <c:if test="${empty courses}">
                        <div class="alert alert-warning text-center" style="padding: 50px;">
                            <span class="glyphicon glyphicon-info-sign" style="font-size: 48px; display: block; margin-bottom: 15px;"></span>
                            <h4>暂无可选课程</h4>
                            <p>请稍后再试或联系管理员</p>
                        </div>
                    </c:if>
                    
                    <c:if test="${not empty courses}">
                        <c:forEach items="${courses}" var="course">
                            <div class="course-card">
                                <div class="row">
                                    <div class="col-md-9">
                                        <div class="course-title">
                                            <span class="glyphicon glyphicon-book"></span> 
                                            ${course.courseName}
                                            <span class="label label-primary" style="margin-left: 10px;">${course.courseCode}</span>
                                        </div>
                                        <div class="course-info">
                                            <span><span class="glyphicon glyphicon-user"></span> 教师：${course.teacher.user.realName} (${course.teacher.title})</span>
                                        </div>
                                        <div class="course-info">
                                            <span><span class="glyphicon glyphicon-time"></span> 上课时间：${course.courseTime}</span>
                                            <span><span class="glyphicon glyphicon-map-marker"></span> 上课地点：${course.coursePlace}</span>
                                        </div>
                                        <div class="course-info">
                                            <span><span class="glyphicon glyphicon-credit-card"></span> 学分：${course.credits}学分</span>
                                            <span><span class="glyphicon glyphicon-hourglass"></span> 学时：${course.hours}学时</span>
                                        </div>
                                        <div class="course-info" style="margin-top: 10px;">
                                            <div class="progress" style="width: 300px; margin-bottom: 0;">
                                                <div class="progress-bar progress-bar-custom" 
                                                     role="progressbar" 
                                                     aria-valuenow="${course.currentStudents}" 
                                                     aria-valuemin="0" 
                                                     aria-valuemax="${course.maxStudents}"
                                                     style="width: ${(course.currentStudents * 100) / course.maxStudents}%;">
                                                </div>
                                            </div>
                                            <span style="margin-left: 10px;">
                                                已选：${course.currentStudents}/${course.maxStudents}人
                                                <c:if test="${course.currentStudents >= course.maxStudents}">
                                                    <span class="label label-danger">已满</span>
                                                </c:if>
                                                <c:if test="${course.currentStudents < course.maxStudents}">
                                                    <span class="label label-success">可选</span>
                                                </c:if>
                                            </span>
                                        </div>
                                    </div>
                                    <div class="col-md-3 text-center" style="border-left: 1px solid #eee; padding-top: 20px;">
                                        <c:choose>
                                            <c:when test="${course.currentStudents >= course.maxStudents}">
                                                <button class="btn btn-default btn-block" disabled>
                                                    <span class="glyphicon glyphicon-ban-circle"></span> 已满
                                                </button>
                                            </c:when>
                                            <c:otherwise>
                                                <button class="btn btn-primary btn-select btn-block" 
                                                        onclick="selectCourse(${course.courseId})">
                                                    <span class="glyphicon glyphicon-ok-circle"></span> 选课
                                                </button>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                        
                        <div class="pagination-container">
                            <ul class="pagination">
                                <c:if test="${page > 1}">
                                    <li>
                                        <a href="<c:url value='/student/course/list?page=1&limit=${limit}&keyword=${keyword}'/>">
                                            <span class="glyphicon glyphicon-step-backward"></span>
                                        </a>
                                    </li>
                                    <li>
                                        <a href="<c:url value='/student/course/list?page=${page-1}&limit=${limit}&keyword=${keyword}'/>">
                                            <span class="glyphicon glyphicon-chevron-left"></span>
                                        </a>
                                    </li>
                                </c:if>
                                
                                <c:forEach begin="1" end="${totalPages}" var="i">
                                    <c:choose>
                                        <c:when test="${i == page}">
                                            <li class="active"><a href="#">${i}</a></li>
                                        </c:when>
                                        <c:otherwise>
                                            <li>
                                                <a href="<c:url value='/student/course/list?page=${i}&limit=${limit}&keyword=${keyword}'/>">
                                                    ${i}
                                                </a>
                                            </li>
                                        </c:otherwise>
                                    </c:choose>
                                </c:forEach>
                                
                                <c:if test="${page < totalPages}">
                                    <li>
                                        <a href="<c:url value='/student/course/list?page=${page+1}&limit=${limit}&keyword=${keyword}'/>">
                                            <span class="glyphicon glyphicon-chevron-right"></span>
                                        </a>
                                    </li>
                                    <li>
                                        <a href="<c:url value='/student/course/list?page=${totalPages}&limit=${limit}&keyword=${keyword}'/>">
                                            <span class="glyphicon glyphicon-step-forward"></span>
                                        </a>
                                    </li>
                                </c:if>
                            </ul>
                            <p class="text-muted">共 ${total} 条记录，当前第 ${page}/${totalPages} 页</p>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
    <script>
        function selectCourse(courseId) {
            if(confirm('确定要选择这门课程吗？')) {
                $.ajax({
                    url: '<c:url value="/student/course/select"/>',
                    type: 'POST',
                    data: {
                        courseId: courseId
                    },
                    success: function(result) {
                        if(result.success) {
                            alert(result.message);
                            location.reload();
                        } else {
                            alert(result.message);
                        }
                    },
                    error: function() {
                        alert('选课失败，请稍后重试');
                    }
                });
            }
        }
    </script>
</body>
</html>
