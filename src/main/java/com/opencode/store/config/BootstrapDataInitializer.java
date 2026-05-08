package com.opencode.store.config;

import com.opencode.store.entity.AppUser;
import com.opencode.store.entity.StoreSubscription;
import com.opencode.store.entity.UserRole;
import com.opencode.store.repository.AppUserRepository;
import com.opencode.store.repository.StoreSubscriptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class BootstrapDataInitializer {

    @Bean
    public CommandLineRunner initSecurityAndSubscription(AppUserRepository appUserRepository,
                                                         StoreSubscriptionRepository storeSubscriptionRepository,
                                                         PasswordEncoder passwordEncoder,
                                                         @Value("${app.auth.username:admin}") String adminUsername,
                                                         @Value("${app.auth.password:change_me}") String adminPassword,
                                                         @Value("${app.store.name:Мой магазин}") String storeName,
                                                         @Value("${app.store.tenant-code:demo-store}") String tenantCode,
                                                         @Value("${app.store.billing-email:owner@example.com}") String billingEmail) {
        return args -> {
            if (storeSubscriptionRepository.findTopByOrderByIdAsc().isEmpty()) {
                StoreSubscription subscription = new StoreSubscription();
                subscription.setStoreName(storeName);
                subscription.setTenantCode(tenantCode);
                subscription.setPlanName("START");
                subscription.setStatus("TRIAL");
                subscription.setMaxUsers(3);
                subscription.setBillingEmail(billingEmail);
                subscription.setBarcodeEnabled(true);
                subscription.setStartedOn(LocalDate.now());
                subscription.setExpiresOn(LocalDate.now().plusDays(30));
                storeSubscriptionRepository.save(subscription);
            }

            String normalizedAdminUsername = adminUsername.trim().toLowerCase();
            AppUser admin = appUserRepository.findByUsername(normalizedAdminUsername).orElseGet(AppUser::new);
            if (admin.getId() == null) {
                admin.setUsername(normalizedAdminUsername);
                admin.setFullName("Администратор");
            }

            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(UserRole.ADMIN);
            admin.setEnabled(true);
            appUserRepository.save(admin);
        };
    }
}
