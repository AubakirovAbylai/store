package com.opencode.store.config;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;

public class SingleSeatAuthenticationProvider implements AuthenticationProvider {

    private final DaoAuthenticationProvider delegate;
    private final SessionRegistry sessionRegistry;

    public SingleSeatAuthenticationProvider(DaoAuthenticationProvider delegate, SessionRegistry sessionRegistry) {
        this.delegate = delegate;
        this.sessionRegistry = sessionRegistry;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        if (!(authentication instanceof UsernamePasswordAuthenticationToken token)) {
            return delegate.authenticate(authentication);
        }

        if (hasAnyActiveSession()) {
            throw new SessionAuthenticationException("В приложении уже есть активная сессия. Сначала выйди из текущего входа.");
        }

        try {
            return delegate.authenticate(authentication);
        } catch (BadCredentialsException exception) {
            throw exception;
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return delegate.supports(authentication);
    }

    private boolean hasAnyActiveSession() {
        return sessionRegistry.getAllPrincipals().stream()
                .flatMap(principal -> sessionRegistry.getAllSessions(principal, false).stream())
                .findAny()
                .isPresent();
    }
}
