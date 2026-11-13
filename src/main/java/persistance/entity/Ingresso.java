package persistance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "ingresso")
@Getter
@Setter

public class Ingresso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veicolo_id", nullable = false)
    private Veicolo veicolo;

    @Column(name = "data_ingresso", nullable = false)
    private LocalDateTime dataIngresso;

    @Column(name = "data_accettazione")
    private LocalDateTime dataAccettazione;

    @Column(name = "data_inizio_lavorazione")
    private LocalDateTime dataInizioLavorazione;

    @Column(name = "data_fine_lavorazione")
    private LocalDateTime dataFineLavorazione;

    @Column(name = "data_ritiro")
    private LocalDateTime dataRitiro;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato", nullable = false, length = 20)
    private StatoLavorazione stato;

    @Column(name = "descrizione_problema", length = 1000)
    private String descrizioneProblema;

    @Column(name = "note", length = 1000)
    private String note;

    //non c'e un campo unico come targa o codice fiscale, quindi si confronta l'id
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Ingresso other = (Ingresso) obj;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}