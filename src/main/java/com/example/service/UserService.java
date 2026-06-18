package com.example.service;

import com.example.dto.UserCreateRequest;
import com.example.dto.UserResponse;
import com.example.dto.UserUpdateRequest;
import com.example.entity.DiseaseType;
import com.example.entity.User;
import com.example.entity.UserRole;
import com.example.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用户服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 创建用户
     */
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        // 检查CRM ID是否已存在
        if (userRepository.existsByCrmId(request.getCrmId())) {
            throw new IllegalArgumentException("CRM ID已存在: " + request.getCrmId());
        }
        
        // 检查用户名是否已存在
        if (request.getUsername() != null && !request.getUsername().trim().isEmpty()) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new IllegalArgumentException("用户名已存在: " + request.getUsername());
            }
        }
        
        // 检查邮箱是否已存在
        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("邮箱已存在: " + request.getEmail());
            }
        }
        
        // 检查手机号是否已存在
        if (request.getMobile() != null && !request.getMobile().trim().isEmpty()) {
            if (userRepository.existsByMobile(request.getMobile())) {
                throw new IllegalArgumentException("手机号已存在: " + request.getMobile());
            }
        }
        
        // 创建用户实体
        User user = new User();
        user.setCrmId(request.getCrmId());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        
        // 设置角色（如果提供，否则默认为 USER）
        if (request.getRole() != null) {
            user.setRole(UserRole.valueOf(request.getRole()));
        } else {
            user.setRole(UserRole.USER);
        }
        
        // 加密密码
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        
        // 关联顾问（通过顾问 CRM ID 列表转换为顾问 ID）
        if (request.getAdvisorCrmIds() != null && !request.getAdvisorCrmIds().isEmpty()) {
            for (String advisorCrmId : request.getAdvisorCrmIds()) {
                if (advisorCrmId == null || advisorCrmId.trim().isEmpty()) continue;
                userRepository.findByCrmId(advisorCrmId.trim()).ifPresent(advisor -> {
                    if (advisor.getRole() == UserRole.CONSULTANT) {
                        user.getAdvisorIds().add(advisor.getId());
                    } else {
                        log.warn("CRM ID {} 对应的用户不是顾问角色，跳过关联", advisorCrmId);
                    }
                });
            }
        }

        User savedUser = userRepository.save(user);
        log.info("创建用户成功，ID: {}, CRM ID: {}, 角色: {}", savedUser.getId(), savedUser.getCrmId(), savedUser.getRole());
        
        return convertToResponse(savedUser);
    }
    
    /**
     * 根据ID获取用户
     */
    public Optional<UserResponse> getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据CRM ID获取用户
     */
    public Optional<UserResponse> getUserByCrmId(String crmId) {
        return userRepository.findByCrmId(crmId)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据用户名获取用户
     */
    public Optional<UserResponse> getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::convertToResponse);
    }
    
    /**
     * 分页获取所有用户
     */
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据关键词搜索用户（支持crmId、username、email、mobile的模糊搜索）
     */
    public Page<UserResponse> searchUsers(String keyword, Pageable pageable) {
        return userRepository.searchUsers(keyword, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据关键词和文件数量范围搜索用户
     * @param keyword 搜索关键词（可为空）
     * @param minFileCount 最小文件数量（可为null）
     * @param maxFileCount 最大文件数量（可为null）
     * @param pageable 分页参数
     */
    public Page<UserResponse> searchUsersWithFileCount(String keyword, Long minFileCount, Long maxFileCount, Pageable pageable) {
        return userRepository.searchUsersWithFileCount(keyword, minFileCount, maxFileCount, pageable)
                .map(this::convertToResponse);
    }

    /**
     * 根据关键词、文件数量范围和疾病类型搜索用户
     * @param keyword 搜索关键词（可为空）
     * @param minFileCount 最小文件数量（可为null）
     * @param maxFileCount 最大文件数量（可为null）
     * @param diseaseType 疾病类型（可为null）
     * @param pageable 分页参数
     */
    public Page<UserResponse> searchUsersWithFilters(String keyword,
                                                     Long minFileCount,
                                                     Long maxFileCount,
                                                     DiseaseType diseaseType,
                                                     Pageable pageable) {
        return userRepository.searchUsersWithFilters(keyword, minFileCount, maxFileCount, diseaseType, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据关键词、文件数量范围、疾病类型和角色搜索用户
     * @param keyword 搜索关键词（可为空）
     * @param minFileCount 最小文件数量（可为null）
     * @param maxFileCount 最大文件数量（可为null）
     * @param diseaseType 疾病类型（可为null）
     * @param role 用户角色（可为null，表示不限制）
     * @param pageable 分页参数
     */
    public Page<UserResponse> searchUsersWithFiltersAndRole(String keyword,
                                                            Long minFileCount,
                                                            Long maxFileCount,
                                                            DiseaseType diseaseType,
                                                            UserRole role,
                                                            Pageable pageable) {
        return userRepository.searchUsersWithFiltersAndRole(keyword, minFileCount, maxFileCount, diseaseType, role, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据角色获取用户（分页）
     */
    public Page<UserResponse> getUsersByRole(UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据顾问ID获取用户列表（分页）
     * 只返回advisorIds集合中包含该顾问ID的用户
     */
    public Page<UserResponse> getUsersByAdvisorId(Long advisorId, Pageable pageable) {
        return userRepository.findByAdvisorId(advisorId, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 根据顾问ID和关键词搜索用户（分页）
     * 只返回advisorIds包含该顾问ID且匹配关键词的用户
     */
    public Page<UserResponse> searchUsersByAdvisorId(String keyword, Long advisorId, Pageable pageable) {
        return userRepository.searchUsersByAdvisorId(keyword, advisorId, pageable)
                .map(this::convertToResponse);
    }

    /**
     * 根据顾问ID、关键词、文件数量范围和疾病类型搜索用户（分页）
     * 只返回advisorIds包含该顾问ID且匹配所有筛选条件的用户
     */
    public Page<UserResponse> searchUsersWithFiltersByAdvisorId(String keyword,
                                                                Long minFileCount,
                                                                Long maxFileCount,
                                                                DiseaseType diseaseType,
                                                                Long advisorId,
                                                                Pageable pageable) {
        return userRepository.searchUsersWithFiltersByAdvisorId(keyword, minFileCount, maxFileCount, diseaseType, advisorId, pageable)
                .map(this::convertToResponse);
    }
    
    /**
     * 更新用户信息
     */
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID: " + id));
        
        // 检查用户名是否已被其他用户使用
        if (request.getUsername() != null && !request.getUsername().trim().isEmpty()) {
            if (!request.getUsername().equals(user.getUsername())) {
                if (userRepository.existsByUsername(request.getUsername())) {
                    throw new IllegalArgumentException("用户名已存在: " + request.getUsername());
                }
                user.setUsername(request.getUsername());
            }
        }
        
        // 检查邮箱是否已被其他用户使用
        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            if (!request.getEmail().equals(user.getEmail())) {
                if (userRepository.existsByEmail(request.getEmail())) {
                    throw new IllegalArgumentException("邮箱已存在: " + request.getEmail());
                }
                user.setEmail(request.getEmail());
            }
        }
        
        // 检查手机号是否已被其他用户使用
        if (request.getMobile() != null && !request.getMobile().trim().isEmpty()) {
            if (!request.getMobile().equals(user.getMobile())) {
                if (userRepository.existsByMobile(request.getMobile())) {
                    throw new IllegalArgumentException("手机号已存在: " + request.getMobile());
                }
                user.setMobile(request.getMobile());
            }
        }
        
        // 更新密码
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        
        // 更新角色
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        
        User updatedUser = userRepository.save(user);
        log.info("更新用户成功，ID: {}, 角色: {}", updatedUser.getId(), updatedUser.getRole());
        
        return convertToResponse(updatedUser);
    }
    
    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("用户不存在，ID: " + id);
        }
        userRepository.deleteById(id);
        log.info("删除用户成功，ID: {}", id);
    }
    
    /**
     * 验证密码
     */
    public boolean verifyPassword(Long userId, String rawPassword) {
        return userRepository.findById(userId)
                .map(user -> passwordEncoder.matches(rawPassword, user.getPasswordHash()))
                .orElse(false);
    }
    
    /**
     * 根据用户名或邮箱或手机号查找用户（用于登录）
     */
    public Optional<UserResponse> findUserForLogin(String identifier) {
        return userRepository.findByUsernameOrEmailOrMobile(identifier, identifier, identifier)
                .map(this::convertToResponse);
    }
    
    /**
     * 批量创建用户
     */
    @Transactional
    public List<UserResponse> createUsers(List<UserCreateRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("用户列表不能为空");
        }
        
        List<UserResponse> createdUsers = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        for (int i = 0; i < requests.size(); i++) {
            UserCreateRequest request = requests.get(i);
            try {
                // 检查CRM ID是否已存在，若存在则更新关联顾问信息
                Optional<User> existingUserOpt = userRepository.findByCrmId(request.getCrmId());
                if (existingUserOpt.isPresent()) {
                    User existingUser = existingUserOpt.get();
                    // 更新关联顾问（通过顾问 CRM ID 列表转换为顾问 ID，覆盖原有关联）
                    if (request.getAdvisorCrmIds() != null && !request.getAdvisorCrmIds().isEmpty()) {
                        existingUser.getAdvisorIds().clear();
                        for (String advisorCrmId : request.getAdvisorCrmIds()) {
                            if (advisorCrmId == null || advisorCrmId.trim().isEmpty()) continue;
                            Optional<User> advisorOpt = userRepository.findByCrmId(advisorCrmId.trim());
                            if (advisorOpt.isPresent()) {
                                User advisor = advisorOpt.get();
                                if (advisor.getRole() == UserRole.CONSULTANT) {
                                    existingUser.getAdvisorIds().add(advisor.getId());
                                } else {
                                    log.warn("批量更新: CRM ID {} 对应的用户不是顾问角色，跳过关联", advisorCrmId);
                                }
                            } else {
                                log.warn("批量更新: 找不到 advisorCrmId={} 对应的用户，跳过关联", advisorCrmId);
                            }
                        }
                    }
                    User savedUser = userRepository.save(existingUser);
                    createdUsers.add(convertToResponse(savedUser));
                    log.info("用户已存在，更新关联顾问成功，ID: {}, CRM ID: {}", savedUser.getId(), savedUser.getCrmId());
                    continue;
                }
                
                // 检查用户名是否已存在，若重复则自动追加数字后缀
                if (request.getUsername() != null && !request.getUsername().trim().isEmpty()) {
                    String username = request.getUsername().trim();
                    if (userRepository.existsByUsername(username)) {
                        int suffix = 1;
                        while (userRepository.existsByUsername(username + suffix)) {
                            suffix++;
                        }
                        username = username + suffix;
                        log.info("用户名已存在，自动调整为: {}", username);
                    }
                    request.setUsername(username);
                }
                
                // 检查邮箱是否已存在
                if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
                    if (userRepository.existsByEmail(request.getEmail())) {
                        errors.add(String.format("第%d个用户: 邮箱已存在: %s", i + 1, request.getEmail()));
                        continue;
                    }
                }
                
                // 检查手机号是否已存在
                if (request.getMobile() != null && !request.getMobile().trim().isEmpty()) {
                    if (userRepository.existsByMobile(request.getMobile())) {
                        errors.add(String.format("第%d个用户: 手机号已存在: %s", i + 1, request.getMobile()));
                        continue;
                    }
                }
                
                // 创建用户实体
                User user = new User();
                user.setCrmId(request.getCrmId());
                user.setUsername(request.getUsername());
                user.setEmail(request.getEmail());
                user.setMobile(request.getMobile());

                // 设置角色（如果提供，否则默认为 USER）
                if (request.getRole() != null) {
                    user.setRole(UserRole.valueOf(request.getRole()));
                } else {
                    user.setRole(UserRole.USER);
                }
                // 加密密码
                if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
                    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                }
                
                // 关联顾问（通过顾问 CRM ID 列表转换为顾问 ID）
                if (request.getAdvisorCrmIds() != null && !request.getAdvisorCrmIds().isEmpty()) {
                    for (String advisorCrmId : request.getAdvisorCrmIds()) {
                        if (advisorCrmId == null || advisorCrmId.trim().isEmpty()) continue;
                        userRepository.findByCrmId(advisorCrmId.trim()).ifPresent(advisor -> {
                            if (advisor.getRole() == UserRole.CONSULTANT) {
                                user.getAdvisorIds().add(advisor.getId());
                            } else {
                                log.warn("批量创建: CRM ID {} 对应的用户不是顾问角色，跳过关联", advisorCrmId);
                            }
                        });
                    }
                }

                User savedUser = userRepository.save(user);
                createdUsers.add(convertToResponse(savedUser));
                log.info("批量创建用户成功，ID: {}, CRM ID: {}", savedUser.getId(), savedUser.getCrmId());
                
            } catch (Exception e) {
                log.error("批量创建用户失败，第{}个用户: {}", i + 1, e.getMessage(), e);
                errors.add(String.format("第%d个用户: %s", i + 1, e.getMessage()));
            }
        }
        
        if (createdUsers.isEmpty() && !errors.isEmpty()) {
            throw new IllegalArgumentException("批量创建用户失败:\n" + String.join("\n", errors));
        }
        
        if (!errors.isEmpty()) {
            log.warn("批量创建用户部分失败，成功: {}, 失败: {}", createdUsers.size(), errors.size());
        }
        
        return createdUsers;
    }
    
    /**
     * 修改用户密码（管理员功能）
     */
    @Transactional
    public UserResponse changePassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID: " + id));
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("新密码不能为空");
        }
        
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        User updatedUser = userRepository.save(user);
        log.info("修改用户密码成功，ID: {}", id);
        
        return convertToResponse(updatedUser);
    }
    
    /**
     * 获取所有顾问用户列表
     */
    public List<UserResponse> getAllConsultants() {
        return userRepository.findByRole(UserRole.CONSULTANT).stream()
                .map(this::convertToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 为普通用户关联顾问（管理员功能）
     * @param userId 普通用户 ID
     * @param advisorId 顾问用户 ID
     */
    @Transactional
    public UserResponse assignAdvisor(Long userId, Long advisorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID: " + userId));
        User advisor = userRepository.findById(advisorId)
                .orElseThrow(() -> new IllegalArgumentException("顾问不存在，ID: " + advisorId));
        if (advisor.getRole() != UserRole.CONSULTANT) {
            throw new IllegalArgumentException("指定用户不是顾问角色，ID: " + advisorId);
        }
        user.getAdvisorIds().add(advisorId);
        User saved = userRepository.save(user);
        log.info("为用户 {} 关联顾问 {} 成功", userId, advisorId);
        return convertToResponse(saved);
    }

    /**
     * 取消普通用户与顾问的关联（管理员功能）
     * @param userId 普通用户 ID
     * @param advisorId 顾问用户 ID
     */
    @Transactional
    public UserResponse removeAdvisor(Long userId, Long advisorId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID: " + userId));
        // 用新集合替换，确保 JPA 能检测到集合变化并正确删除关联记录
        java.util.Set<Long> newIds = new java.util.HashSet<>(user.getAdvisorIds());
        newIds.remove(advisorId);
        user.setAdvisorIds(newIds);
        User saved = userRepository.save(user);
        log.info("取消用户 {} 与顾问 {} 的关联成功", userId, advisorId);
        return convertToResponse(saved);
    }

    /**
     * 设置用户角色（管理员功能）
     */
    @Transactional
    public UserResponse setUserRole(Long id, UserRole role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在，ID: " + id));
        
        if (role == null) {
            throw new IllegalArgumentException("角色不能为空");
        }
        
        user.setRole(role);
        User updatedUser = userRepository.save(user);
        log.info("设置用户角色成功，ID: {}, 角色: {}", id, role);
        
        return convertToResponse(updatedUser);
    }
    
    /**
     * 将User实体转换为UserResponse DTO
     */
    private UserResponse convertToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .crmId(user.getCrmId())
                .username(user.getUsername())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .diseaseTypes(user.getDiseaseTypes())
                .advisorIds(user.getAdvisorIds())
                .build();
    }
}

