package exemplosreflexao.modelo;

import exemplosreflexao.anotacoes.ChavePrimaria;
import exemplosreflexao.anotacoes.Comprimento;
import exemplosreflexao.anotacoes.NaoNulo;

/**
 *
 * @author Prof. Dr. David Buzatto
 */
public class Pais {
    
    @ChavePrimaria
    private Long id;
    
    @NaoNulo
    private String nome;
    
    @NaoNulo
    @Comprimento( max = 2 )
    private String sigla;

    public Pais( Long id, String nome, String sigla ) {
        this.id = id;
        this.nome = nome;
        this.sigla = sigla;
    }

    public Long getId() {
        return id;
    }

    public void setId( Long id ) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome( String nome ) {
        this.nome = nome;
    }

    public String getSigla() {
        return sigla;
    }

    public void setSigla( String sigla ) {
        this.sigla = sigla;
    }
    
}
