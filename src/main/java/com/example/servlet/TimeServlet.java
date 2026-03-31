package com.example.servlet;

import com.example.util.TimezoneUtil;
import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {
    private transient TemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(false);

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String timezone = TimezoneUtil.resolveTimezone(request);
        String currentDateTime = TimezoneUtil.formatCurrentDateTime(timezone);

        String requestTimezone = request.getParameter("timezone");
        if (requestTimezone != null && !requestTimezone.isBlank()) {
            Cookie cookie = TimezoneUtil.buildTimezoneCookie(timezone);
            response.addCookie(cookie);
        }

        response.setContentType("text/html; charset=UTF-8");

        Map<String, Object> model = new HashMap<>();
        model.put("currentDateTime", currentDateTime);
        model.put("timezone", timezone);

        Context context = new Context(request.getLocale(), model);
        Writer writer = response.getWriter();
        templateEngine.process("time", context, writer);
    }
}
