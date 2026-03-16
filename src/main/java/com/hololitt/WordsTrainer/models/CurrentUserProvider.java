package com.hololitt.WordsTrainer.models;

import com.hololitt.WordsTrainer.Config.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.nio.file.AccessDeniedException;

@Component
public class CurrentUserProvider {

    public Long getUserId() throws AccessDeniedException {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth == null ||
                !auth.isAuthenticated() ||
                auth.getPrincipal().equals("anonymousUser")) {
            throw new AccessDeniedException("User is not authenticated");
        }

        return ((CustomUserDetails) auth.getPrincipal()).getId();
    }
}
