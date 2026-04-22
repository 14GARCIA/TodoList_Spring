package com.example.todoList.Filter;
import java.io.IOException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.todoList.User.IUserRepository;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class FilterTaskAuth extends OncePerRequestFilter{
    @Autowired
    private IUserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
            var path = request.getRequestURI();
            if(path.startsWith("/tasks/")){
                
            var authorization = request.getHeader("Authorization");
            var authEncoded = authorization.substring("Basic".length()).trim();

            //Decodifiquei a string authEncoded para obter a string original no formato "username:password"
            byte[] authDecoded = Base64.getDecoder().decode(authEncoded);
            var authString = new String(authDecoded);

            //Quebrei a string authString para obter o nome de usuário e a senha
            String[] credentials = authString.split(":");
            String userName = credentials[0];
            String password = credentials[1];
            
            //checando se o usuário existe
            var user = this.userRepository.findByUserName(userName);
            if(user == null ){
                response.sendError(401);
            } else{
                var passwordVerify = BCrypt.verifyer().verify(password.toCharArray(), user.getPassword());

                if(passwordVerify.verified){
                    request.setAttribute("userId", user.getId());
                    filterChain.doFilter(request, response);
                }else{
                    response.sendError(401);
                }
            }

            } else{
                    filterChain.doFilter(request, response);
                }



        
    }
    



}
