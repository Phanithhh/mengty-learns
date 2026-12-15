package dev.minibank.account;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    /** SELECT ... FOR UPDATE in id order, so two transfers can never wait for each other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id in :ids order by a.id")
    List<Account> lockAllInIdOrder(Collection<UUID> ids);

    // These return ids, not entities. Loading the entity before locking it could
    // leave an old balance in the persistence context.
    @Query("select a.id from Account a where a.id = :id and a.owner.subject = :subject")
    Optional<UUID> findOwnedId(UUID id, String subject);

    @Query("select a.id from Account a where a.accountNo = :accountNo and a.kind = dev.minibank.account.Account.Kind.CUSTOMER")
    Optional<UUID> findIdByAccountNo(String accountNo);

    @Query("select a from Account a where a.owner.subject = :subject order by a.accountNo")
    List<Account> findOwned(String subject);

    @Query("select a from Account a join fetch a.owner")
    List<Account> findAllWithOwner();
}
