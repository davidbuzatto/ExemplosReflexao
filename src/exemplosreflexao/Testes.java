package exemplosreflexao;

import exemplosreflexao.geradores.GeradorDDL;
import exemplosreflexao.geradores.GeradorDML;
import exemplosreflexao.modelo.Pais;

/**
 * Testes.
 * 
 * @author Prof. Dr. David Buzatto
 */
public class Testes {
    
    public static void main( String[] args ) {
        
        System.out.println( "*** create table ***" );
        System.out.println( GeradorDDL.gerarCreateTable( Pais.class ) );
        
        Pais p = new Pais( 1L, "Brasil", "BR" );
        
        System.out.println( "\n*** insert ***" );
        System.out.println( GeradorDML.gerarInsert( p ) );
        
        System.out.println( "\n*** update ***" );
        System.out.println( GeradorDML.gerarUpdate( p ) );
        
        System.out.println( "\n*** delete ***" );
        System.out.println( GeradorDML.gerarDelete( p ) );
        
    }
    
}
