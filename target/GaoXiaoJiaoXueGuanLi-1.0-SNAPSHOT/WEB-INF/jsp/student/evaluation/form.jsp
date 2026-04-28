<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta http-equiv="X-UA-Compatible" content="IE=edge">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>课程评教 - 学生端</title>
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
        .main-content {
            background: white;
            border-radius: 5px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
            padding: 20px;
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
        .evaluation-info {
            background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
            padding: 20px;
            border-radius: 10px;
            margin-bottom: 20px;
        }
        .evaluation-info h4 {
            color: #333;
            margin-top: 0;
            margin-bottom: 15px;
        }
        .evaluation-item {
            padding: 20px;
            border: 1px solid #e0e0e0;
            border-radius: 10px;
            margin-bottom: 15px;
        }
        .evaluation-item:hover {
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }
        .evaluation-item-title {
            font-weight: bold;
            color: #333;
            margin-bottom: 10px;
        }
        .evaluation-item-desc {
            color: #666;
            font-size: 12px;
            margin-bottom: 15px;
        }
        .rating-scale {
            display: flex;
            justify-content: space-between;
            max-width: 500px;
        }
        .rating-option {
            text-align: center;
            cursor: pointer;
        }
        .rating-option input[type="radio"] {
            width: 20px;
            height: 20px;
            cursor: pointer;
        }
        .rating-option label {
            display: block;
            cursor: pointer;
            font-size: 12px;
            margin-top: 5px;
            color: #666;
        }
        .text-area-box textarea {
            width: 100%;
            min-height: 100px;
            border: 1px solid #ddd;
            border-radius: 5px;
            padding: 10px;
            resize: vertical;
        }
        .btn-submit {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border: none;
            color: white;
            padding: 12px 40px;
            font-size: 16px;
        }
        .btn-submit:hover {
            color: white;
            opacity: 0.9;
        }
        .score-display {
            text-align: center;
            font-size: 18px;
            font-weight: bold;
            color: #667eea;
            margin-top: 5px;
        }
        .alert-tips {
            background-color: #fff3cd;
            border-color: #ffeaa7;
            color: #856404;
        }
        .item-number {
            display: inline-block;
            width: 28px;
            height: 28px;
            line-height: 28px;
            text-align: center;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border-radius: 50%;
            margin-right: 10px;
            font-size: 14px;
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
                    <span class="glyphicon glyphicon-pencil"></span> 课程评教
                    <a href="<c:url value='/student/evaluation/pending'/>" class="btn btn-default pull-right">
                        <span class="glyphicon glyphicon-arrow-left"></span> 返回
                    </a>
                </h3>
            </div>

            <div class="evaluation-info">
                <h4><span class="glyphicon glyphicon-info-sign"></span> 评教课程信息</h4>
                <div class="row">
                    <div class="col-md-6">
                        <p><strong>课程名称：</strong>${evaluation.course.courseName}</p>
                        <p><strong>课程代码：</strong>${evaluation.course.courseCode}</p>
                    </div>
                    <div class="col-md-6">
                        <p><strong>授课教师：</strong>${evaluation.teacher.user.realName}</p>
                        <p><strong>学分：</strong>${evaluation.course.credits} 学分</p>
                    </div>
                </div>
            </div>

            <div class="alert alert-tips">
                <span class="glyphicon glyphicon-exclamation-sign"></span> 
                <strong>提示：</strong>请认真完成以下评教内容，您的评价将有助于教师改进教学质量。评教结果是匿名的，请放心填写。
            </div>

            <form id="evaluationForm">
                <input type="hidden" name="evaluationId" value="${evaluation.evaluationId}">
                
                <c:forEach items="${evaluationItems}" var="item" varStatus="status">
                    <div class="evaluation-item">
                        <div class="evaluation-item-title">
                            <span class="item-number">${status.index + 1}</span>
                            ${item.itemName}
                        </div>
                        
                        <c:if test="${item.itemType == 'SCORE'}">
                            <c:if test="${not empty item.itemDescription}">
                                <div class="evaluation-item-desc">
                                    <span class="glyphicon glyphicon-info-sign"></span> ${item.itemDescription}
                                </div>
                            </c:if>
                            
                            <div class="rating-scale" data-item-id="${item.itemId}" data-max-score="${item.maxScore}">
                                <c:set var="maxScore" value="${item.maxScore != null ? item.maxScore : 100}" />
                                <c:set var="step" value="${maxScore / 5}" />
                                
                                <c:forEach begin="0" end="4" var="i">
                                    <c:set var="scoreValue" value="${maxScore - i * step}" />
                                    <c:choose>
                                        <c:when test="${i == 0}">
                                            <c:set var="label" value="非常满意" />
                                        </c:when>
                                        <c:when test="${i == 1}">
                                            <c:set var="label" value="满意" />
                                        </c:when>
                                        <c:when test="${i == 2}">
                                            <c:set var="label" value="一般" />
                                        </c:when>
                                        <c:when test="${i == 3}">
                                            <c:set var="label" value="不满意" />
                                        </c:when>
                                        <c:otherwise>
                                            <c:set var="label" value="非常不满意" />
                                        </c:otherwise>
                                    </c:choose>
                                    
                                    <div class="rating-option">
                                        <input type="radio" name="score_${item.itemId}" value="${scoreValue}" 
                                               id="score_${item.itemId}_${i}" class="score-radio">
                                        <label for="score_${item.itemId}_${i}">${label}</label>
                                    </div>
                                </c:forEach>
                            </div>
                            <div class="score-display" id="scoreDisplay_${item.itemId}">当前评分：--</div>
                        </c:if>
                        
                        <c:if test="${item.itemType == 'TEXT'}">
                            <div class="text-area-box">
                                <textarea name="text_${item.itemId}" placeholder="请输入您的${item.itemName}（可选）"></textarea>
                            </div>
                        </c:if>
                    </div>
                </c:forEach>

                <div class="text-center" style="margin-top: 30px; padding: 20px;">
                    <button type="button" class="btn btn-submit" id="submitBtn" onclick="submitEvaluation()">
                        <span class="glyphicon glyphicon-ok"></span> 提交评教
                    </button>
                </div>
            </form>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/jquery@1.12.4/dist/jquery.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@3.3.7/dist/js/bootstrap.min.js"></script>
    <script>
        $('.score-radio').change(function() {
            var itemId = $(this).closest('.rating-scale').data('item-id');
            var score = $(this).val();
            $('#scoreDisplay_' + itemId).text('当前评分：' + score + ' 分');
        });

        function submitEvaluation() {
            var evaluationId = $('input[name="evaluationId"]').val();
            
            var submitBtn = $('#submitBtn');
            submitBtn.prop('disabled', true).html('<span class="glyphicon glyphicon-refresh glyphicon-spin"></span> 提交中...');
            
            var formData = new FormData();
            formData.append('evaluationId', evaluationId);
            
            $('input[type="radio"]:checked').each(function() {
                formData.append($(this).attr('name'), $(this).val());
            });
            
            $('textarea').each(function() {
                var name = $(this).attr('name');
                var value = $(this).val();
                if (value && value.trim() !== '') {
                    formData.append(name, value);
                }
            });
            
            $.ajax({
                url: '<c:url value="/student/evaluation/submit"/>',
                type: 'POST',
                data: formData,
                processData: false,
                contentType: false,
                success: function(result) {
                    submitBtn.prop('disabled', false).html('<span class="glyphicon glyphicon-ok"></span> 提交评教');
                    
                    if (result.success) {
                        alert('评教提交成功！感谢您的参与。');
                        window.location.href = '<c:url value="/student/evaluation/pending"/>';
                    } else {
                        alert('提交失败：' + result.message);
                    }
                },
                error: function() {
                    submitBtn.prop('disabled', false).html('<span class="glyphicon glyphicon-ok"></span> 提交评教');
                    alert('提交失败，请稍后重试');
                }
            });
        }
    </script>
</body>
</html>
