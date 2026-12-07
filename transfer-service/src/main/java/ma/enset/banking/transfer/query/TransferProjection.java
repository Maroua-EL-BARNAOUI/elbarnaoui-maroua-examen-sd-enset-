package ma.enset.banking.transfer.query;

import ma.enset.banking.transfer.aggregates.TransferStatus;
import ma.enset.banking.transfer.aggregates.TransferType;
import ma.enset.banking.transfer.events.TransferCreatedEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transfers", indexes = @Index(name = "idx_transfer_beneficiary", columnList = "beneficiary_id"))
public class TransferProjection {

    @Id
    private UUID id;

    @Column(name = "beneficiary_id", nullable = false)
    private UUID beneficiaryId;

    @Column(nullable = false, length = 24)
    private String ribSource;

    // La représentation décimale conserve la précision sur H2 et PostgreSQL.
    @Column(name = "montant", nullable = false, columnDefinition = "text")
    private String montantDecimal;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "created_at", nullable = false)
    private Instant date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferStatus etat;

    protected TransferProjection() {
    }

    public TransferProjection(TransferCreatedEvent event) {
        id = event.id();
        beneficiaryId = event.beneficiaryId();
        ribSource = event.ribSource();
        montantDecimal = event.montant().toString();
        description = event.description();
        date = event.date();
        type = event.type();
        etat = event.etat();
    }

    public void changeStatus(TransferStatus status) {
        etat = status;
    }

    public TransferView toView() {
        return new TransferView(id, beneficiaryId, ribSource, new BigDecimal(montantDecimal),
                description, date, type, etat);
    }
}
