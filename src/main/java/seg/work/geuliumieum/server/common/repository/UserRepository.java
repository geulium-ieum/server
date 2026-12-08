package seg.work.geuliumieum.server.common.repository;

import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import seg.work.geuliumieum.server.common.entity.User;
import seg.work.geuliumieum.server.config.security.UserRole;

public interface UserRepository extends BaseRepository<User> {

    boolean existsByEmailAndDeletedAtIsNull(String email);

    Optional<User> findByEmailAndDeletedAtIsNull(String email);

    Optional<User> findByRoleAndEmailAndDeletedAtIsNull(UserRole role, String email);

    Optional<User> findByRoleInAndEmailAndDeletedAtIsNull(Collection<UserRole> role, String email);

    Optional<User> findByRoleAndNameAndPhoneAndDeletedAtIsNull(UserRole role, String name, String phone);

    Slice<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Slice<User> findAllByEmailAndDeletedAtIsNull(String email, Pageable pageable);
}