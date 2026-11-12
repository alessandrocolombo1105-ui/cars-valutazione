package web.model;

import lombok.Getter;

@Getter
public class Risultato {
    private final boolean ok;

    private final String messaggioerrore;

    private Risultato (boolean ok, String messaggioerrore) {
        this.ok = ok;
        this.messaggioerrore = messaggioerrore;
    }

    public static Risultato successo(){return new Risultato(true, "successo");}

    public static Risultato falso(String messaggio){return new Risultato(false, messaggio);}

}
