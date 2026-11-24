package com.mycompany.bd2.censoia.controller;

import com.mycompany.bd2.censoia.config.Config;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;

/** HTTP Basic for small internal deployments; require TLS outside localhost. */
@WebFilter("/*")
public class ProtecaoFilter implements Filter {
    private static final ConcurrentHashMap<String, Window> COUNTERS = new ConcurrentHashMap<>();
    private static class Window { long starts = System.currentTimeMillis(); int count; }

    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "no-referrer");
        resp.setHeader("Cache-Control", "no-store");
        if (!req.isSecure() && !"127.0.0.1".equals(req.getRemoteAddr())
                && !"0:0:0:0:0:0:0:1".equals(req.getRemoteAddr())) {
            resp.sendError(403, "HTTPS obrigatório"); return;
        }
        String user = Config.get("app.usuario"), pass = Config.get("app.senha");
        if (user == null || user.isBlank() || pass == null || pass.length() < 16) {
            resp.sendError(503, "Autenticação não configurada"); return;
        }
        String authorization = req.getHeader("Authorization");
        boolean valid = false;
        if (authorization != null && authorization.startsWith("Basic ")) {
            try {
                byte[] decoded = Base64.getDecoder().decode(authorization.substring(6));
                String credentials = new String(decoded, StandardCharsets.UTF_8);
                int pos = credentials.indexOf(':');
                if (pos > 0) {
                    valid = constantTime(credentials.substring(0, pos), user)
                        & constantTime(credentials.substring(pos + 1), pass);
                }
            } catch (IllegalArgumentException ignored) { }
        }
        if (!valid) {
            resp.setHeader("WWW-Authenticate", "Basic realm=\"CensoIA\"");
            resp.sendError(401, "Autenticação necessária"); return;
        }
        if (req.getRequestURI().endsWith("/api/agente") && "POST".equals(req.getMethod())) {
            String key = req.getRemoteAddr();
            if (COUNTERS.size() > 10000) COUNTERS.clear();
            Window win = COUNTERS.computeIfAbsent(key, k -> new Window());
            synchronized (win) {
                long now = System.currentTimeMillis();
                if (now - win.starts >= 60000) { win.starts = now; win.count = 0; }
                if (++win.count > 10) { resp.sendError(429, "Limite de requisições"); return; }
            }
            String type = req.getContentType();
            if (type == null || !type.toLowerCase(java.util.Locale.ROOT).startsWith("application/json")) {
                resp.sendError(415, "Apenas JSON"); return;
            }
            if (req.getContentLengthLong() > 8192) {
                resp.sendError(413, "Requisição muito grande"); return;
            }
            // Block browser cross-origin form submission; allow same-origin or tools without Origin.
            String origin = req.getHeader("Origin");
            if (origin != null && !origin.equals(req.getScheme() + "://" + req.getServerName()
                    + ((req.getServerPort()==80 || req.getServerPort()==443) ? "" : ":" + req.getServerPort()))) {
                resp.sendError(403, "Origem não permitida"); return;
            }
        }
        chain.doFilter(request, response);
    }
    private static boolean constantTime(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
