package com.example.security;

import com.example.entity.User;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 从数据库加载用户用于登录认证
 *
 * 支持使用：username / email / mobile 登录
 */
@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        String id = identifier == null ? "" : identifier.trim();
        if (id.isEmpty()) {
            throw new UsernameNotFoundException("登录账号不能为空");
        }

        User user = userRepository.findByUsernameOrEmailOrMobile(id, id, id)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在或账号错误"));

        if (user.getPasswordHash() == null || user.getPasswordHash().trim().isEmpty()) {
            // 避免出现“空密码也能登录”的误用场景
            throw new UsernameNotFoundException("该账号未设置密码，无法登录");
        }

        return new AppUserDetails(user, id);
    }
}

