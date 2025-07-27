package com.consoleadmin.zer0balance.service;

import com.consoleadmin.zer0balance.dto.AuthDTO;
import com.consoleadmin.zer0balance.dto.ProfileDTO;
import com.consoleadmin.zer0balance.entity.ProfileEntity;
import com.consoleadmin.zer0balance.repository.ProfileRepository;
import com.consoleadmin.zer0balance.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService  {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Value("${app.activation.url}")
    private String activationUrl;

    public ProfileDTO registerProfile(ProfileDTO profileDTO) {
        ProfileEntity newProfile = toEntity(profileDTO);
        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile = profileRepository.save(newProfile);
        String activationLink = activationUrl + "/api/v1.0/activate?token=" + newProfile.getActivationToken();
        String subject = "Welcome to Zer0Money, Activate your Account Now : ) ";
        String emailBody = "<div style='max-width:600px;margin:auto;border-radius:10px;overflow:hidden;"
                + "box-shadow:0 5px 15px rgba(0,0,0,0.1);font-family:Segoe UI,sans-serif;'>"
                + "<div style='background: linear-gradient(135deg, #43cea2, #185a9d); padding: 20px;'>"
                + "<h2 style='color:white; text-align:center; margin:0;'>🎉 Welcome to Zer0Balance!</h2></div>"
                // Body
                + "<div style='padding: 20px; color:#333;'>"
                + "<p>Hi <strong>" + profileDTO.getFullName() + "</strong>,</p>"
                + "<p>We're excited to have you on board! You're just one click away from unlocking the full potential of <strong>Zer0Balance</strong>.</p>"
                + "<p>Click the button below to activate your account and get started:</p>"
                // CTA Button
                + "<div style='text-align:center;margin:30px 0;'>"
                + "<a href='" + activationLink + "' style='display:inline-block;padding:12px 24px;"
                + "background: linear-gradient(135deg, #667eea, #764ba2);"
                + "color:#fff;text-decoration:none;border-radius:30px;font-weight:bold;font-size:16px;'>"
                + "✅ Activate My Account</a></div>"
                + "<p>If the button doesn't work, copy and paste the following link into your browser:</p>"
                + "<p style='word-break:break-all;'>" + activationLink + "</p>"
                + "<p>Thanks for joining us,<br/><strong style='color:#185a9d;'>The Zer0Balance Team</strong></p>"
                + "</div></div>";

        emailService.sendEmail(newProfile.getEmail(), subject, emailBody);
        return toDTO(newProfile);
    }


    public ProfileEntity toEntity(ProfileDTO profileDTO) {
        return ProfileEntity.builder()
                .id(profileDTO.getId())
                .fullName(profileDTO.getFullName())
                .email(profileDTO.getEmail())
                .password(passwordEncoder.encode(profileDTO.getPassword()))
                .profileImageUrl(profileDTO.getProfileImageUrl())
                .createdAt(profileDTO.getCreatedAt())
                .updatedAt(profileDTO.getUpdatedAt())
                .build();

    }

    public ProfileDTO toDTO(ProfileEntity profileEntity) {
        return ProfileDTO.builder()
                .id(profileEntity.getId())
                .fullName(profileEntity.getFullName())
                .email(profileEntity.getEmail())
                .password(profileEntity.getPassword())
                .profileImageUrl(profileEntity.getProfileImageUrl())
                .createdAt(profileEntity.getCreatedAt())
                .updatedAt(profileEntity.getUpdatedAt())
                .build();
    }

    public boolean activateProfile(String activationToken) {
        return profileRepository.findByActivationToken(activationToken)
                .map(profile -> {
                    profile.setIsActive(true);
                    profileRepository.save(profile);
                    return true;
                })
                .orElse(false);
    }

    public boolean isAccountActive(String email) {
        return profileRepository.findByEmail(email)
                .map(ProfileEntity::getIsActive)
                .orElse(false);
    }

    public ProfileEntity getCurrentProfile() {
        Authentication authentication =  SecurityContextHolder.getContext().getAuthentication();
        return profileRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: "+ authentication.getName()));

    }

    public ProfileDTO getPublicProfile(String email) {
        ProfileEntity currentUser = null;
        if(email == null) {
            currentUser = getCurrentProfile();
        }
        else {
            currentUser = profileRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: "+ email));
        }

        return ProfileDTO.builder()
                .id(currentUser.getId())
                .fullName(currentUser.getFullName())
                .email(currentUser.getEmail())
                .profileImageUrl(currentUser.getProfileImageUrl())
                .createdAt(currentUser.getCreatedAt())
                .updatedAt(currentUser.getUpdatedAt())
                .build();
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {
        try{
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(), authDTO.getPassword()));
            String token = jwtUtil.generateToken(authDTO.getEmail());
            return Map.of(
                    "token", token,
                    "user", getPublicProfile(authDTO.getEmail())
                    );
        } catch (Exception e) {
            throw new RuntimeException("Invalid email or password");
        }
    }
}
