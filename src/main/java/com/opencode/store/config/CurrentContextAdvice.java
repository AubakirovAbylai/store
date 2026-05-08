package com.opencode.store.config;

import com.opencode.store.service.StoreService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class CurrentContextAdvice {

    private final StoreService storeService;

    public CurrentContextAdvice(StoreService storeService) {
        this.storeService = storeService;
    }

    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication authentication) {
        return isAuthenticated(authentication) ? authentication.getName() : null;
    }

    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication authentication) {
        return hasRole(authentication, "ROLE_ADMIN");
    }

    @ModelAttribute("isManager")
    public boolean isManager(Authentication authentication) {
        return hasRole(authentication, "ROLE_MANAGER");
    }

    @ModelAttribute("isCashier")
    public boolean isCashier(Authentication authentication) {
        return hasRole(authentication, "ROLE_CASHIER");
    }

    @ModelAttribute("currentSubscription")
    public Object currentSubscription() {
        return storeService.getSubscriptionSummary();
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean hasRole(Authentication authentication, String authority) {
        return isAuthenticated(authentication)
                && authentication.getAuthorities().stream().anyMatch(grantedAuthority -> authority.equals(grantedAuthority.getAuthority()));
    }
}
