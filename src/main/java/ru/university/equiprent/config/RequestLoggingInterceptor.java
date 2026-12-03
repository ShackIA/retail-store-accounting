package ru.university.equiprent.config;


import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import ru.university.equiprent.mapper.HttpMethodColors;
import ru.university.equiprent.model.ANSIColor;

@Slf4j
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    // A thread-safe map to store start times for each request

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull Object handler)
            throws Exception {

        String requestedURI = request.getRequestURI();
        if (requestedURI.startsWith("/css") || requestedURI.startsWith("/js") || requestedURI.startsWith("/images")) {
            return true;
        }
        // Capture the start time of the request
        request.setAttribute("startTime", System.currentTimeMillis());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = (authentication != null && authentication.isAuthenticated()) ? authentication.getName()
                : "anonymous";
        String method = request.getMethod();

        log
                .info(HttpMethodColors.getMethodColor(method) + "User: " + userName + " requested URL: "
                        + request.getRequestURI() + " [" + method + "]" + ANSIColor.RESET.getCode());
        return true;
    }

    @Override
public void afterCompletion(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull Object handler,
        Exception exception) {

    String requestedURI = request.getRequestURI();

    if (requestedURI.startsWith("/css") ||
            requestedURI.startsWith("/js") ||
            requestedURI.startsWith("/images")) {
        return;
    }

    Long startTime = (Long) request.getAttribute("startTime");

    long elapsedTime = startTime != null
            ? System.currentTimeMillis() - startTime
            : 0;

    Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

    String userName = (authentication != null && authentication.isAuthenticated())
            ? authentication.getName()
            : "anonymous";

    String method = request.getMethod();

    log.info(HttpMethodColors.getMethodColor(method)
            + "User: " + userName
            + " completed URL: " + requestedURI
            + " [" + method + "]"
            + " | Status: " + response.getStatus()
            + " | Time: " + elapsedTime + " ms"
            + ANSIColor.RESET.getCode());

    if (exception != null) {
        log.error("Request processing failed: " + requestedURI, exception);
    }
}

    

}
