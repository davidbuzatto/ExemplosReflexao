package exemplosreflexao.geradores;

import exemplosreflexao.anotacoes.ChavePrimaria;
import exemplosreflexao.anotacoes.Comprimento;
import exemplosreflexao.anotacoes.NaoNulo;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

/**
 * Classe abstrata com método para geração de código SQL (DDL) para criação de
 * tabelas.
 * 
 * @author Prof. Dr. David Buzatto
 */
public abstract class GeradorDDL {
    
    /**
     * Exemplo inicial e super simples de análise de uma classe e geração
     * de DDL da mesma.
     * 
     * @param klass A classe a ser processada.
     * @return A instrução CREATE TABLE correspondente.
     */
    public static String gerarCreateTable( Class klass ) {
        
        String nomeTabela = klass.getSimpleName().toLowerCase();
        
        String templateDDL =
            """
            CREATE TABLE %s(
            %s%s
            );""";
        
        String templateColuna = "%s %s,\n";
        String templatePk = "    CONSTRAINT pk_%s PRIMARY KEY ( %s )";
        String colunaPk = null;
        
        StringBuilder definicaoColunas = new StringBuilder();
        Field[] campos = klass.getDeclaredFields();
        
        for ( int i = 0; i < campos.length; i++ ) {
            
            Field campo = campos[i];
            Class tipoCampo = campo.getType();
            Annotation[] anotacoes = campo.getAnnotations();
            
            String nomeColuna = campo.getName();
            String tipoColuna = "";
            
            if ( tipoCampo == Long.class ) {
                tipoColuna = "INT";
            } else if ( tipoCampo == String.class ) {
                tipoColuna = "VARCHAR({{tamanho}})";
            }
            
            boolean tamanhoVarcharOk = false;
            
            for ( Annotation a : anotacoes ) {
                if ( a instanceof ChavePrimaria ) {
                    tipoColuna += " NOT NULL";
                    colunaPk = nomeColuna;
                } else if ( a instanceof Comprimento c ) {
                    tipoColuna = substituirTamanho( tipoColuna, c.max() );
                    tamanhoVarcharOk = true;
                } else if ( a instanceof NaoNulo ) {
                    tipoColuna += " NOT NULL";
                }
            }
            
            if ( !tamanhoVarcharOk ) {
                tipoColuna = substituirTamanho( tipoColuna, 255 );
            }
            
            definicaoColunas
                .append( "    " )
                .append( String.format( templateColuna, nomeColuna, tipoColuna ) );
            
        }
        
        
        templatePk = String.format( templatePk, nomeTabela, colunaPk );
        return String.format( templateDDL, nomeTabela, definicaoColunas, templatePk );
        
    }
    
    private static String substituirTamanho( String definicaoColuna, Object valor ) {
        return definicaoColuna.replace( "{{tamanho}}", String.valueOf( valor ) );
    }
    
}
