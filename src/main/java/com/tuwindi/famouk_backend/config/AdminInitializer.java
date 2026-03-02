package com.tuwindi.famouk_backend.config;


import com.tuwindi.famouk_backend.entity.Admin;
import com.tuwindi.famouk_backend.entity.Utilisateur;
import com.tuwindi.famouk_backend.entity.enums.Role;
import com.tuwindi.famouk_backend.repository.AdminRepository;
import com.tuwindi.famouk_backend.repository.UtilisateurRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {
    @Value("${admin_username}")
    String userName;
    @Value("${admin_email}")
    String email;
    @Value("${admin_password}")
    String passWord;

    private AdminRepository adminRepository;
    private PasswordEncoder passwordEncoder;

    public AdminInitializer(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    @Transactional
    public CommandLineRunner initAdmin(){
        return args -> {
            if(adminRepository.findByEmail(email).isEmpty()){
                Admin admin = new Admin();
                admin.setNom(userName);
                admin.setPrenom("Admin");
                admin.setEmail(email);
                admin.setMotDePasse(passwordEncoder.encode(passWord));
                admin.setRole(Role.SUPERADMIN);
                adminRepository.save(admin);
                System.out.println("Admin par defaut créé ");
            }else {
                System.out.println(" Admin déjà existant.");
            }
        };
    }
}
