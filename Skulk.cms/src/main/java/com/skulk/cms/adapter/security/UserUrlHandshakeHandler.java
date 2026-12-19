
package com.skulk.cms.adapter.security;

import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * Define o "usuário" da conexão WebSocket como o userUrl contido no JWT do cookie "token".
 * É esse nome que o convertAndSendToUser(...) usa para entregar a mensagem na sessão certa.
 */
@Component
@RequiredArgsConstructor
public class UserUrlHandshakeHandler extends DefaultHandshakeHandler {
    private final JwtService jwtService;

    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        if (request instanceof ServletServerHttpRequest servletRequest) {
            Cookie[] cookies = servletRequest.getServletRequest().getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("token".equals(cookie.getName()) && jwtService.validateToken(cookie.getValue())) {
                        String userUrl = jwtService.extractUsername(cookie.getValue());
                        return new UserUrlPrincipal(userUrl);
                    }
                }
            }
        }
        return super.determineUser(request, wsHandler, attributes);
    }

    private record UserUrlPrincipal(String name) implements Principal {
        @Override
        public String getName() {
            return name;
        }
    }
}
 