package br.com.globrito.biocatalogo.model;

/** Característica comum a tudo que é persistido: um identificador gerado pelo banco. */
public abstract class EntidadeBase {

    private Long id;

    public Long getId() {
        return id;
    }

    /** O identificador só pode ser definido uma vez. */
    public void setId(long id) {
        if (this.id != null) {
            throw new IllegalStateException("O id de uma entidade não pode ser alterado");
        }
        this.id = id;
    }
}
