package com.example.repository;

import com.example.entity.DiseaseType;
import com.example.entity.User;
import com.example.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户数据访问接口
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据CRM ID查找用户
     */
    Optional<User> findByCrmId(String crmId);

    /**
     * 根据用户名查找用户
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据邮箱查找用户
     */
    Optional<User> findByEmail(String email);

    /**
     * 根据手机号查找用户
     */
    Optional<User> findByMobile(String mobile);

    /**
     * 检查CRM ID是否存在
     */
    boolean existsByCrmId(String crmId);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 检查手机号是否存在
     */
    boolean existsByMobile(String mobile);

    /**
     * 根据用户名或邮箱或手机号查找用户（用于登录）
     */
    Optional<User> findByUsernameOrEmailOrMobile(String username, String email, String mobile);

    /**
     * 分页查询所有用户
     */
    Page<User> findAll(Pageable pageable);

    /**
     * 根据关键词搜索用户（支持crmId、username、email、mobile的模糊搜索）
     * 注意：keyword不应为空，如果为空应使用findAll方法
     */
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<User> searchUsers(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 根据关键词和文件数量范围搜索用户
     * 使用 LEFT JOIN + GROUP BY + HAVING 替代相关子查询，避免 N×2 次额外查询
     * @param keyword 搜索关键词（可为空）
     * @param minFileCount 最小文件数量（可为null，表示不限制）
     * @param maxFileCount 最大文件数量（可为null，表示不限制）
     */
    @Query(value = "SELECT u FROM User u " +
           "LEFT JOIN FileInfo f ON f.businessId = u.crmId " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "       LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "GROUP BY u.id " +
           "HAVING (:minFileCount IS NULL OR COUNT(f.id) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR COUNT(f.id) <= :maxFileCount)",
           countQuery = "SELECT COUNT(DISTINCT u.id) FROM User u " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "       LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:minFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) <= :maxFileCount)")
    Page<User> searchUsersWithFileCount(@Param("keyword") String keyword,
                                        @Param("minFileCount") Long minFileCount,
                                        @Param("maxFileCount") Long maxFileCount,
                                        Pageable pageable);

    /**
     * 根据关键词、文件数量范围和疾病类型搜索用户
     * 使用 LEFT JOIN + GROUP BY + HAVING 替代相关子查询，避免 N×2 次额外查询
     * @param keyword 搜索关键词（可为空）
     * @param minFileCount 最小文件数量（可为null，表示不限制）
     * @param maxFileCount 最大文件数量（可为null，表示不限制）
     * @param diseaseType 疾病类型（可为null，表示不限制）
     */
    @Query(value = "SELECT u FROM User u " +
           "LEFT JOIN FileInfo f ON f.businessId = u.crmId " +
           "LEFT JOIN u.diseaseTypes dt " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "       LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:diseaseType IS NULL OR dt = :diseaseType) " +
           "GROUP BY u.id " +
           "HAVING (:minFileCount IS NULL OR COUNT(f.id) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR COUNT(f.id) <= :maxFileCount)",
           countQuery = "SELECT COUNT(DISTINCT u.id) FROM User u " +
           "LEFT JOIN u.diseaseTypes dt " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "       LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:diseaseType IS NULL OR dt = :diseaseType) " +
           "AND (:minFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) <= :maxFileCount)")
    Page<User> searchUsersWithFilters(@Param("keyword") String keyword,
                                      @Param("minFileCount") Long minFileCount,
                                      @Param("maxFileCount") Long maxFileCount,
                                      @Param("diseaseType") DiseaseType diseaseType,
                                      Pageable pageable);

    /**
     * 根据关键词、文件数量范围、疾病类型和角色搜索用户
     * 使用 LEFT JOIN + GROUP BY + HAVING 替代相关子查询，避免 N×2 次额外查询
     * @param keyword 搜索关键词（可为空）
     * @param minFileCount 最小文件数量（可为null，表示不限制）
     * @param maxFileCount 最大文件数量（可为null，表示不限制）
     * @param diseaseType 疾病类型（可为null，表示不限制）
     * @param role 用户角色（可为null，表示不限制）
     */
    @Query(value = "SELECT u FROM User u " +
           "LEFT JOIN FileInfo f ON f.businessId = u.crmId " +
           "LEFT JOIN u.diseaseTypes dt " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "       LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:diseaseType IS NULL OR dt = :diseaseType) " +
           "AND (:role IS NULL OR u.role = :role) " +
           "GROUP BY u.id " +
           "HAVING (:minFileCount IS NULL OR COUNT(f.id) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR COUNT(f.id) <= :maxFileCount)",
           countQuery = "SELECT COUNT(DISTINCT u.id) FROM User u " +
           "LEFT JOIN u.diseaseTypes dt " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR " +
           "       LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "       LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:diseaseType IS NULL OR dt = :diseaseType) " +
           "AND (:role IS NULL OR u.role = :role) " +
           "AND (:minFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) <= :maxFileCount)")
    Page<User> searchUsersWithFiltersAndRole(@Param("keyword") String keyword,
                                             @Param("minFileCount") Long minFileCount,
                                             @Param("maxFileCount") Long maxFileCount,
                                             @Param("diseaseType") DiseaseType diseaseType,
                                             @Param("role") UserRole role,
                                             Pageable pageable);

    /**
     * 根据角色查询用户（分页）
     */
    Page<User> findByRole(UserRole role, Pageable pageable);

    /**
     * 根据角色查询用户（不分页，用于获取所有顾问列表）
     */
    java.util.List<User> findByRole(UserRole role);

    /**
     * 根据顾问ID查询用户（分页）
     * 查询advisorIds集合中包含指定顾问ID的所有用户
     * 使用JOIN方式确保只返回有顾问分配的用户
     */
    @Query("SELECT DISTINCT u FROM User u " +
           "JOIN u.advisorIds advisor " +
           "WHERE advisor = :advisorId")
    Page<User> findByAdvisorId(@Param("advisorId") Long advisorId, Pageable pageable);

    /**
     * 根据顾问ID和关键词搜索用户（分页）
     * 只返回advisorIds包含该顾问ID且匹配关键词的用户
     */
    @Query("SELECT DISTINCT u FROM User u " +
           "JOIN u.advisorIds advisor " +
           "WHERE advisor = :advisorId AND " +
           "(LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<User> searchUsersByAdvisorId(@Param("keyword") String keyword,
                                      @Param("advisorId") Long advisorId,
                                      Pageable pageable);

    /**
     * 根据顾问ID、关键词、文件数量范围和疾病类型搜索用户（分页）
     * 只返回advisorIds包含该顾问ID且匹配所有筛选条件的用户
     * 使用 LEFT JOIN + GROUP BY + HAVING 替代相关子查询，避免 N×2 次额外查询
     */
    @Query(value = "SELECT u FROM User u " +
           "JOIN u.advisorIds advisor " +
           "LEFT JOIN FileInfo f ON f.businessId = u.crmId " +
           "LEFT JOIN u.diseaseTypes dt " +
           "WHERE advisor = :advisorId " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:diseaseType IS NULL OR dt = :diseaseType) " +
           "GROUP BY u.id " +
           "HAVING (:minFileCount IS NULL OR COUNT(f.id) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR COUNT(f.id) <= :maxFileCount)",
           countQuery = "SELECT COUNT(DISTINCT u.id) FROM User u " +
           "JOIN u.advisorIds advisor " +
           "LEFT JOIN u.diseaseTypes dt " +
           "WHERE advisor = :advisorId " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(COALESCE(u.crmId, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(u.username, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(u.email, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(u.mobile, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:diseaseType IS NULL OR dt = :diseaseType) " +
           "AND (:minFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) >= :minFileCount) " +
           "AND (:maxFileCount IS NULL OR " +
           "     (SELECT COUNT(f.id) FROM FileInfo f WHERE f.businessId = u.crmId) <= :maxFileCount)")
    Page<User> searchUsersWithFiltersByAdvisorId(@Param("keyword") String keyword,
                                                  @Param("minFileCount") Long minFileCount,
                                                  @Param("maxFileCount") Long maxFileCount,
                                                  @Param("diseaseType") DiseaseType diseaseType,
                                                  @Param("advisorId") Long advisorId,
                                                  Pageable pageable);
}
