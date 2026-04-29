package com.gxjy.exception;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LogManager.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(HttpServletRequest request, HttpServletResponse response, Exception e) {
        logger.error("发生异常：", e);
        
        ModelAndView mv = new ModelAndView();
        
        if (isAjaxRequest(request)) {
            mv.setViewName("jsonView");
            mv.addObject("success", false);
            mv.addObject("message", "系统异常：" + e.getMessage());
            return mv;
        }
        
        if (e instanceof AccessDeniedException) {
            mv.setViewName("error/403");
            mv.addObject("message", "您没有权限访问此页面");
        } else {
            mv.setViewName("error/500");
            mv.addObject("message", "系统异常：" + e.getMessage());
        }
        
        mv.addObject("exception", e);
        mv.addObject("url", request.getRequestURL());
        return mv;
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String accept = request.getHeader("accept");
        String xRequestedWith = request.getHeader("X-Requested-With");
        return (accept != null && accept.contains("application/json"))
                || (xRequestedWith != null && xRequestedWith.equals("XMLHttpRequest"));
    }
}
