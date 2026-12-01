package org.example.memorymapjms.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class XslStylesheetFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);
        chain.doFilter(request, wrapper);

        String xsl = xslFor(request.getRequestURI());
        String contentType = wrapper.getContentType();
        byte[] content = wrapper.getContentAsByteArray();

        boolean isXml = contentType != null && contentType.contains("xml");
        boolean isSuccess = wrapper.getStatus() >= 200 && wrapper.getStatus() < 300;

        if (xsl != null && isXml && isSuccess && content.length > 0) {
            String body = new String(content, StandardCharsets.UTF_8);
            String instruction = "<?xml-stylesheet type=\"text/xsl\" href=\"" + xsl + "\"?>";

            int insertAt = body.startsWith("<?xml") ? body.indexOf("?>") + 2 : 0;
            body = body.substring(0, insertAt) + instruction + body.substring(insertAt);

            wrapper.resetBuffer();
            wrapper.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
        }

        wrapper.copyBodyToResponse();
    }

    private String xslFor(String uri) {
        if (uri.startsWith("/api/persons")) {
            return "/xsl/persons.xsl";
        }
        if (uri.startsWith("/api/burial-locations")) {
            return "/xsl/burial-locations.xsl";
        }
        return null;
    }
}