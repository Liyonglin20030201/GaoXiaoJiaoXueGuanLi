<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>学业进度跟踪 - 学生端</title>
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
        .progress-card {
            padding: 25px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .progress-card:hover {
            box-shadow: 0 4px 15px rgba(0,0,0,0.1);
        }
        .progress-card h4 {
            color: #333;
            margin-top: 0;
            margin-bottom: 20px;
        }
        .credit-display {
            text-align: center;
            padding: 20px;
        }
        .credit-value {
            font-size: 36px;
            font-weight: bold;
            color: #667eea;
        }
        .credit-label {
            font-size: 14px;
            color: #666;
            margin-top: 5px;
        }
        .credit-divider {
            font-size: 36px;
            color: #ddd;
            margin: 0 10px;
        }
        .progress-bar-container {
            margin-top: 20px;
        }
        .progress-bar-container .progress {
            height: 30px;
            border-radius: 15px;
            background-color: #e8e8e8;
        }
        .progress-bar-container .progress-bar {
            line-height: 30px;
            font-size: 14px;
            border-radius: 15px;
        }
        .progress-bar-total {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }
        .progress-bar-compulsory {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        }
        .progress-bar-elective {
            background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
        }
        .warning-box {
            background-color: #fff3cd;
            border: 1px solid #ffeaa7;
            border-radius: 10px;
            padding: 15px;
            margin-top: 15px;
        }
        .warning-box .glyphicon {
            color: #856404;
            margin-right: 10px;
        }
        .warning-box p {
            color: #856404;
            margin: 0;
        }
        .success-box {
            background-color: #d4edda;
            border: 1px solid #c3e6cb;
            border-radius: 10px;
            padding: 15px;
            margin-top: 15px;
        }
        .success-box .glyphicon {
            color: #155724;
            margin-right: 10px;
        }
        .success-box p {
            color: #155724;
            margin: 0;
        }
        .stat-card {
            text-align: center;
            padding: 20px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
        }
        .stat-card:hover {
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .stat-icon {
            font-size: 36px;
            margin-bottom: 10px;
        }
        .stat-value {
            font-size: 28px;
            font-weight: bold;
        }
        .stat-label {
            color: #666;
            font-size: 14px;
            margin-top: 5px;
        }
        .stat-total { color: #667eea; }
        .stat-compulsory { color: #f5576c; }
        .stat-elective { color: #4facfe; }
        .stat-passed { color: #28a745; }
        .stat-failed { color: #dc3545; }
        .info-section {
            background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
            padding: 20px;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .info-section h4 {
            color: #333;
            margin-top: 0;
            margin-bottom: 15px;
        }
        .info-section p {
            color: #666;
            margin: 5px 0;
        }
        .row-gap {
            margin-bottom: 20px;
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
                        <a href="<c:url value='/student/evaluation/pending'/>" class="list-group-item">
                            <span class="glyphicon glyphicon-pencil"></span> 在线评教
                        </a>
                        <a href="<c:url value='/student/progress'/>" class="list-group-item active">
                            <span class="glyphicon glyphicon-stats"></span> 学业进度
                        </a>
                    </div>
                </div>
            </div>
            
            <div class="col-md-9">
                <div class="main-content">
                    <div class="page-header">
                        <h3>
                            <span class="glyphicon glyphicon-stats"></span> 学业进度跟踪
                        </h3>
                    </div>

                    <c:if test="${isGraduationEligible}">
                        <div class="success-box">
                            <p><span class="glyphicon glyphicon-ok-circle"></span> <strong>恭喜！</strong>您已满足毕业学分要求，可以顺利毕业！</p>
                        </div>
                    </c:if>

                    <c:if test="${progress.totalWarning || progress.compulsoryWarning || progress.electiveWarning}">
                        <div class="warning-box">
                            <p><span class="glyphicon glyphicon-exclamation-sign"></span> <strong>预警提示：</strong>
                            <c:if test="${progress.compulsoryWarning}">必修学分不足，</c:if>
                            <c:if test="${progress.electiveWarning}">选修学分不足，</c:if>
                            <c:if test="${progress.totalWarning}">总学分不足，</c:if>
                            请及时选课完成学业！</p>
                        </div>
                    </c:if>

                    <div class="info-section">
                        <h4><span class="glyphicon glyphicon-info-sign"></span> 培养方案信息</h4>
                        <div class="row">
                            <div class="col-md-6">
                                <p><strong>专业：</strong>${progress.student.major.majorName}</p>
                                <p><strong>培养方案：</strong>${progress.trainingPlan.planName}</p>
                            </div>
                            <div class="col-md-6">
                                <p><strong>毕业总学分要求：</strong>${progress.totalCreditsRequired} 学分</p>
                                <p><strong>必修学分要求：</strong>${progress.compulsoryCreditsRequired} 学分 | <strong>选修学分要求：</strong>${progress.electiveCreditsRequired} 学分</p>
                            </div>
                        </div>
                    </div>

                    <div class="row row-gap">
                        <div class="col-md-3">
                            <div class="stat-card">
                                <div class="stat-icon stat-total"><span class="glyphicon glyphicon-credit-card"></span></div>
                                <div class="stat-value stat-total">${progress.earnedTotalCredits}<span class="credit-divider">/</span>${progress.totalCreditsRequired}</div>
                                <div class="stat-label">已获总学分</div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-card">
                                <div class="stat-icon stat-compulsory"><span class="glyphicon glyphicon-book"></span></div>
                                <div class="stat-value stat-compulsory">${progress.earnedCompulsoryCredits}<span class="credit-divider">/</span>${progress.compulsoryCreditsRequired}</div>
                                <div class="stat-label">已获必修学分</div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-card">
                                <div class="stat-icon stat-elective"><span class="glyphicon glyphicon-list-alt"></span></div>
                                <div class="stat-value stat-elective">${progress.earnedElectiveCredits}<span class="credit-divider">/</span>${progress.electiveCreditsRequired}</div>
                                <div class="stat-label">已获选修学分</div>
                            </div>
                        </div>
                        <div class="col-md-3">
                            <div class="stat-card">
                                <div class="stat-icon stat-passed"><span class="glyphicon glyphicon-ok-circle"></span></div>
                                <div class="stat-value stat-passed">${progress.creditDetails.passedCourses}</div>
                                <div class="stat-label">已通过课程</div>
                            </div>
                        </div>
                    </div>

                    <div class="row row-gap">
                        <div class="col-md-6">
                            <div class="stat-card">
                                <div class="stat-icon stat-failed"><span class="glyphicon glyphicon-remove-circle"></span></div>
                                <div class="stat-value stat-failed">${progress.creditDetails.failedCourses}</div>
                                <div class="stat-label">未通过课程</div>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <div class="stat-card">
                                <div class="stat-icon stat-total"><span class="glyphicon glyphicon-calendar"></span></div>
                                <div class="stat-value stat-total">${progress.creditDetails.totalCourses}</div>
                                <div class="stat-label">已修课程总数</div>
                            </div>
                        </div>
                    </div>

                    <div class="progress-card">
                        <h4><span class="glyphicon glyphicon-signal"></span> 学分进度</h4>
                        
                        <div class="progress-bar-container">
                            <div class="row" style="margin-bottom: 10px;">
                                <div class="col-md-6">
                                    <strong style="color: #667eea;"><span class="glyphicon glyphicon-credit-card"></span> 总学分进度</strong>
                                </div>
                                <div class="col-md-6 text-right">
                                    <span class="label label-primary">${progress.earnedTotalCredits} / ${progress.totalCreditsRequired} 学分</span>
                                </div>
                            </div>
                            <div class="progress">
                                <div class="progress-bar progress-bar-total" role="progressbar" 
                                     style="width: ${progress.totalProgress}%; min-width: 2em;">
                                    ${progress.totalProgress}%
                                </div>
                            </div>
                        </div>

                        <div class="progress-bar-container" style="margin-top: 25px;">
                            <div class="row" style="margin-bottom: 10px;">
                                <div class="col-md-6">
                                    <strong style="color: #f5576c;"><span class="glyphicon glyphicon-book"></span> 必修学分进度</strong>
                                </div>
                                <div class="col-md-6 text-right">
                                    <span class="label label-danger">${progress.earnedCompulsoryCredits} / ${progress.compulsoryCreditsRequired} 学分</span>
                                </div>
                            </div>
                            <div class="progress">
                                <div class="progress-bar progress-bar-compulsory" role="progressbar" 
                                     style="width: ${progress.compulsoryProgress}%; min-width: 2em;">
                                    ${progress.compulsoryProgress}%
                                </div>
                            </div>
                        </div>

                        <div class="progress-bar-container" style="margin-top: 25px;">
                            <div class="row" style="margin-bottom: 10px;">
                                <div class="col-md-6">
                                    <strong style="color: #4facfe;"><span class="glyphicon glyphicon-list-alt"></span> 选修学分进度</strong>
                                </div>
                                <div class="col-md-6 text-right">
                                    <span class="label label-info">${progress.earnedElectiveCredits} / ${progress.electiveCreditsRequired} 学分</span>
                                </div>
                            </div>
                            <div class="progress">
                                <div class="progress-bar progress-bar-elective" role="progressbar" 
                                     style="width: ${progress.electiveProgress}%; min-width: 2em;">
                                    ${progress.electiveProgress}%
                                </div>
                            </div>
                        </div>
                    </div>

                    <div class="progress-card">
                        <h4><span class="glyphicon glyphicon-list"></span> 毕业要求对比</h4>
                        <div class="table-responsive">
                            <table class="table table-bordered">
                                <thead>
                                    <tr style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
                                        <th class="text-center">学分类型</th>
                                        <th class="text-center">毕业要求</th>
                                        <th class="text-center">已获得</th>
                                        <th class="text-center">还差</th>
                                        <th class="text-center">状态</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td><span class="glyphicon glyphicon-credit-card"></span> 总学分</td>
                                        <td class="text-center"><strong>${requirements.totalCreditsRequired}</strong></td>
                                        <td class="text-center"><strong style="color: #667eea;">${requirements.earnedTotalCredits}</strong></td>
                                        <td class="text-center"><strong style="color: ${requirements.remainingTotalCredits > 0 ? '#dc3545' : '#28a745'};">${requirements.remainingTotalCredits}</strong></td>
                                        <td class="text-center">
                                            <c:choose>
                                                <c:when test="${requirements.remainingTotalCredits <= 0}">
                                                    <span class="label label-success"><span class="glyphicon glyphicon-ok"></span> 已满足</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="label label-warning"><span class="glyphicon glyphicon-exclamation-sign"></span> 未满足</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td><span class="glyphicon glyphicon-book"></span> 必修学分</td>
                                        <td class="text-center"><strong>${requirements.compulsoryCreditsRequired}</strong></td>
                                        <td class="text-center"><strong style="color: #f5576c;">${requirements.earnedCompulsoryCredits}</strong></td>
                                        <td class="text-center"><strong style="color: ${requirements.remainingCompulsoryCredits > 0 ? '#dc3545' : '#28a745'};">${requirements.remainingCompulsoryCredits}</strong></td>
                                        <td class="text-center">
                                            <c:choose>
                                                <c:when test="${requirements.remainingCompulsoryCredits <= 0}">
                                                    <span class="label label-success"><span class="glyphicon glyphicon-ok"></span> 已满足</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="label label-warning"><span class="glyphicon glyphicon-exclamation-sign"></span> 未满足</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                    <tr>
                                        <td><span class="glyphicon glyphicon-list-alt"></span> 选修学分</td>
                                        <td class="text-center"><strong>${requirements.electiveCreditsRequired}</strong></td>
                                        <td class="text-center"><strong style="color: #4facfe;">${requirements.earnedElectiveCredits}</strong></td>
                                        <td class="text-center"><strong style="color: ${requirements.remainingElectiveCredits > 0 ? '#dc3545' : '#28a745'};">${requirements.remainingElectiveCredits}</strong></td>
                                        <td class="text-center">
                                            <c:choose>
                                                <c:when test="${requirements.remainingElectiveCredits <= 0}">
                                                    <span class="label label-success"><span class="glyphicon glyphicon-ok"></span> 已满足</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="label label-warning"><span class="glyphicon glyphicon-exclamation-sign"></span> 未满足</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>

                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
</body>
</html>
