package ma.enset.banking.beneficiary.query;

import ma.enset.banking.beneficiary.aggregates.PersonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "beneficiaries")
public class BeneficiaryProjection {

    @Id
    private UUID id;

    @Column(nullable = false, columnDefinition = "text")
    private String nom;

    @Column(nullable = false, columnDefinition = "text")
    private String prenom;

    @Column(nullable = false, length = 24)
    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PersonType typePersonne;

    protected BeneficiaryProjection() {
    }

    public BeneficiaryProjection(UUID id, String nom, String prenom, String rib, PersonType typePersonne) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.typePersonne = typePersonne;
    }

    public BeneficiaryView toView() {
        return new BeneficiaryView(id, nom, prenom, rib, typePersonne);
    }
}
