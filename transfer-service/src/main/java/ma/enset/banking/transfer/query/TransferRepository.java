package ma.enset.banking.transfer.query;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<TransferProjection, UUID> {

    List<TransferProjection> findByBeneficiaryIdOrderByDateDescIdAsc(UUID beneficiaryId);
}
