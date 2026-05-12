package com.planetlive.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.planetlive.common.response.Result;
import com.planetlive.common.response.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex)
            throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        Result<Void> body = new Result<>();
        body.setCode(ResultCode.FORBIDDEN.getCode());
        body.setMessage(ResultCode.FORBIDDEN.getMessage());
        body.setTimestamp(System.currentTimeMillis());
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
