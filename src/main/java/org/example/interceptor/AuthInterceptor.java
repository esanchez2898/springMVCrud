package org.example.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dto.UserDto;
import org.example.exception.exceptions.SuspendedUserException;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

@Component
public class AuthInterceptor implements HandlerInterceptor {


    private UserService userService;

    @Autowired
    private void initial(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        System.out.println("insideeeeeeeeeeeeeee");
        UserDto authUser = new UserDto();
        authUser.setEnabled((byte) 1);

        try {
            Optional<UserDto> authUserOptional = Optional.ofNullable(userService.getCurrentUser());

            if (authUserOptional.isPresent()) {
                authUser = authUserOptional.get();
            }
        } catch (Exception e) {
        }
        System.out.println("enable = " + authUser.getEnabled());
        if (authUser.getEnabled() == (byte) 0) {
            throw new SuspendedUserException("User deactivated");
        }

        return true;
    }



}
