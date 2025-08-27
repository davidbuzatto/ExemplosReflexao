package exemplosreflexao.geradores;

import exemplosreflexao.anotacoes.ChavePrimaria;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

/**
 * Classe abstrata com métodos para geração de código SQL (DML) para execução
 * de operações básicas.
 * 
 * @author Prof. Dr. David Buzatto
 */
public class GeradorDML {
    
    /**
     * Gera a instrução DML INSERT para um objeto.
     * Observação: esse é apenas um esboço para testes.
     * 
     * @param o O objeto a ser processado.
     * @return O código DML do INSERT para o objeto passado.
     */
    public static String gerarInsert( Object o ) {
        
        Class klass = o.getClass();
        
        String templateInsert = 
            """
            INSERT INTO %s (
            %s
            ) VALUES ( 
            %s
            );""";
        
        String nomeTabela = klass.getSimpleName().toLowerCase();
        String colunas = "";
        String valores = "";
        
        Field[] campos = klass.getDeclaredFields();
        
        for ( int i = 0; i < campos.length; i++ ) {
            
            Field campo = campos[i];
            campo.setAccessible( true );
            
            Class tipo = campo.getType();
            
            if ( i != 0 ) {
                colunas += ",\n";
                valores += ",\n";
            }
            
            colunas += "    " + campo.getName();
            
            try {
                String valor = "";
                if ( tipo == Long.class ) {
                    valor += campo.get( o );
                } else if ( tipo == String.class ) {
                    valor += "'" + campo.get( o ) + "'";
                }
                valores += "    " + valor;
            } catch ( IllegalAccessException exc ) {
                // não deve entrar aqui...
            }
            
        }
        
        return String.format( templateInsert, nomeTabela, colunas, valores );
        
    }
    
    /**
     * Gera a instrução DML UPDATE para um objeto.
     * Observação: esse é apenas um esboço para testes.
     * 
     * @param o O objeto a ser processado.
     * @return O código DML do UPDATE para o objeto passado.
     */
    public static String gerarUpdate( Object o ) {
        
        Class klass = o.getClass();
        
        String templateUpdate = 
            """
            UPDATE %s
            SET
            %s
            %s;""";
        
        String nomeTabela = klass.getSimpleName().toLowerCase();
        String templateColuna = "    %s = %s";
        String templateWhere = "WHERE\n    %s = %s";
        
        String dadosColunas = "";
        String where = "";
        
        Field[] campos = klass.getDeclaredFields();
        boolean buscarChavePrimaria = true;
        
        try {
            for ( int i = 0; i < campos.length; i++ ) {

                Field campo = campos[i];
                campo.setAccessible( true );
                Class tipo = campo.getType();
                
                String coluna = campo.getName();
                String valor = String.valueOf( campo.get( o ) );
                if ( tipo == String.class ) {
                    valor = "'" + valor + "'";
                }
                
                if ( i != 0 ) {
                    dadosColunas += ",\n";
                }
                dadosColunas += String.format( templateColuna, coluna, valor );

                if ( buscarChavePrimaria ) {
                    for ( Annotation a : campo.getAnnotations() ) {
                        if ( a instanceof ChavePrimaria ) {
                            String colunaPk = campo.getName();
                            String valorPk = String.valueOf( campo.get( o ) );
                            if ( tipo == String.class ) {
                                valorPk = "'" + valorPk + "'";
                            }
                            where = String.format( templateWhere, colunaPk, valorPk );
                            buscarChavePrimaria = false;
                        }
                    }
                }
            }
            
        } catch ( IllegalAccessException exc ) {
            // não deve entrar aqui...
        }
        
        return String.format( templateUpdate, nomeTabela, dadosColunas, where );
        
    }
    
    /**
     * Gera a instrução DML DELETE para um objeto.
     * Observação: esse é apenas um esboço para testes.
     * 
     * @param o O objeto a ser processado.
     * @return O código DML do DELETE para o objeto passado.
     */
    public static String gerarDelete( Object o ) {
        
        Class klass = o.getClass();
        
        String templateDelete = "DELETE FROM %s WHERE %s = %s;";
        
        String nomeTabela = klass.getSimpleName().toLowerCase();
        String colunaPk = "";
        String valorPk = "";
        
        Field[] campos = klass.getDeclaredFields();
        
        buscadorChavePrimaria:
        for ( int i = 0; i < campos.length; i++ ) {
            
            Field campo = campos[i];
            campo.setAccessible( true );
            Class tipo = campo.getType();
            
            Annotation[] anotacoes = campo.getAnnotations();
            
            try {
                for ( Annotation a : anotacoes ) {
                    if ( a instanceof ChavePrimaria ) {
                        colunaPk = campo.getName();
                        valorPk = String.valueOf( campo.get( o ) );
                        if ( tipo == String.class ) {
                            valorPk = "'" + valorPk + "'";
                        }
                        break buscadorChavePrimaria;
                    }
                }
            } catch ( IllegalAccessException exc ) {
                // não deve entrar aqui...
            }
            
        }
        
        return String.format( templateDelete, nomeTabela, colunaPk, valorPk );
        
    }
    
}
