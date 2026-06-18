package com.example.controller;

import com.example.entity.User;
import com.example.entity.UserRole;
import com.example.repository.UserRepository;
import com.example.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 登录页面
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;

    /**
     * 登录页面入口
     * 若携带 crmid 参数，则直接通过 CRM ID 免密登录
     */
    @GetMapping("/login")
    public String login(
            @RequestParam(value = "crmid", required = false) String crmId,
            HttpServletRequest request) {

        if (crmId != null && !crmId.trim().isEmpty()) {
            String cleanCrmId = crmId.trim();

            User user = userRepository.findByCrmId(cleanCrmId).orElse(null);
            if (user != null) {
                UserRole role = user.getRole() == null ? UserRole.USER : user.getRole();
                // USER 角色无登录权限
                if (role == UserRole.USER) {
                    log.warn("CRM ID {} 对应用户角色为 USER，无登录权限", cleanCrmId);
                    return "redirect:/login?error";
                }

                AppUserDetails userDetails = new AppUserDetails(user, cleanCrmId);
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);

                // 将 SecurityContext 保存到 Session，使后续请求保持登录态
                HttpSession session = request.getSession(true);
                session.setAttribute(
                        HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                        SecurityContextHolder.getContext());

                log.info("CRM ID 免密登录成功: {}, 角色: {}", cleanCrmId, role);
                return "redirect:/";
            } else {
                log.warn("CRM ID 免密登录失败，用户不存在: {}", cleanCrmId);
                return "redirect:/login?error";
            }
        }

        return "login";
    }
}

