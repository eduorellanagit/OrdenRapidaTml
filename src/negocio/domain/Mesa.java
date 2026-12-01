package negocio.domain;

public class Mesa {

    private int id;
    private int negocioId;
    private int numero;


    public Mesa(int id, int negocioId, int numero) {
        this.id = id;
        this.negocioId = negocioId;
        this.numero = numero;
    }

    public Mesa(int negocioId, int numero) {
        this(0, negocioId, numero);
    }


    public int getId() {
        return id;
    }

    public int getNegocioId() {
        return negocioId;
    }

    public int getNumero() {
        return numero;
    }


    public void setId(int id) {
        this.id = id;
    }

}
