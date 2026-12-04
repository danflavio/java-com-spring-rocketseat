package br.com.danielflavio.todolist.filter;

import java.io.IOException;
import java.util.Base64;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import at.favre.lib.crypto.bcrypt.BCrypt;
import br.com.danielflavio.todolist.user.IUserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class FilterTaskAuth extends OncePerRequestFilter {

    private final IUserRepository userRepository;

    public FilterTaskAuth(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        var servletPath = request.getServletPath();
        
        if (servletPath.startsWith("/tasks")) {
        
            // Pegar Autenticação do usuário
            var authorization = request.getHeader("Authorization");

            if (authorization == null || !authorization.startsWith("Basic")) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            var passwordHashed = authorization.substring("Basic".length()).trim();

            String authDecodeString;
            try {
                byte[] authDecode = Base64.getDecoder().decode(passwordHashed);
                authDecodeString = new String(authDecode);
            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
            
            String[] credentials = authDecodeString.split(":", 2);

            if (credentials.length < 2) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            String username = credentials[0];
            String password = credentials[1];
            
            // Validar se o usuário tem permissão para acessar a rota
            var user = this.userRepository.findByUsername(username);

            if (user.isEmpty()) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            var passwordVerify = BCrypt.verifyer().verify(password.toCharArray(), user.get().getPassword());

            if (!passwordVerify.verified) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            } else {
                request.setAttribute("idUser", user.get().getId());
            }

        }

        filterChain.doFilter(request, response);

    }
    
}
