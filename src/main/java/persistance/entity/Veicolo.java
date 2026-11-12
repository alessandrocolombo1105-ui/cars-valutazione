package persistance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Entity
@Table(name = "veicolo")
@Getter
@Setter

public class Veicolo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "targa", nullable = false, unique = true, length = 10)
    private String targa;

    @Column(name = "marca", nullable = false)
    private String marca;

    @Column(name = "modello", nullable = false)
    private String modello;

    @Column(name = "anno_immatricolazione")
    private Integer annoImmatricolazione;

    @Column(name = "alimentazione")
    private String alimentazione;

    @Column(name = "numero_telaio", unique = true, length = 17)
    private String numeroTelaio;

    @Column(name = "chilometraggio")
    private Integer chilometraggio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Proprietario proprietario;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Veicolo other = (Veicolo) obj;
        return Objects.equals(targa, other.targa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(targa);
    }

}

