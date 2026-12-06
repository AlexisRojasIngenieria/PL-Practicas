package libClases.Compilador.Sintactico;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import libClases.AST.NodoAST;
import libClases.AST.estructuras.*;
import libClases.AST.expresiones.*;
import libClases.Compilador.Lexico.*;
import libClases.Compilador.Semantico.SemanticException;

public class AnalizadorSintactico implements Constantes
{
	private AnalizadorLexico lexico;
	private Token siguienteToken;
	
	private void consumir( int categoria ) throws SintaxException
	{
		if( categoria == siguienteToken.getKind() )
		{
			siguienteToken = lexico.siguienteToken();
		}
		else
	    {
	        int[] esperados = { categoria };
	        throw new SintaxException( siguienteToken , esperados );

	    }
	}
	
	private void identificadorImportacionNoValido( Token tk , TablaSimbolos tablaSimbolos ) throws SemanticException
	{
		if( tablaSimbolos.getFichero(  ).getName().equals( tk.getLexeme() ) )
		{
			int errorcode = SemanticException.LIBRARY_NAME_EXCEPTION;
			throw new SemanticException(errorcode,tk);
		}
	}
	
	private void importacionDuplicada( Token tk , TablaSimbolos tablaSimbolos ) throws SemanticException
	{
		if( tablaSimbolos.getImportacion( tk.getLexeme() ) != null )
		{
			int errorcode = SemanticException.DUPLICATED_LIBRARY_EXCEPTION;
			throw new SemanticException(errorcode,tk);
		}
	}
	
	private void identificadorVariableNoValido( Token tk , TablaSimbolos tablaSimbolos ) throws SemanticException
	{
		if( tablaSimbolos.getFichero(  ).getName().equals( tk.getLexeme() ) || tablaSimbolos.getImportacion( tk.getLexeme() ) != null )
		{
			int errorcode = SemanticException.VARIABLE_NAME_EXCEPTION;
			throw new SemanticException(errorcode,tk);
		}
	}
	
	private Teoria teoria1( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NAME };
		Teoria devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case NAME:
				
				Identificador id = nombre( tablaSimbolos );
				
				List<Importacion> importaciones = teoria2( tablaSimbolos );
				
				List<FBF> formulas = formulas1( tablaSimbolos );
				
				devuelve = new Teoria( id , importaciones , formulas );
				
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private List<Importacion> teoria2( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		List<Importacion> devuelve = new ArrayList<>();
		int esperados[] = { IMPORT , FORMULAS };
		
		switch( siguienteToken.getKind() )
		{
			case IMPORT:
				
				devuelve.add( importacion1( tablaSimbolos ) );
				devuelve.addAll( teoria2( tablaSimbolos ) );
				
				break;
			case FORMULAS:
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private Identificador nombre( TablaSimbolos tablaSimbolos ) throws SintaxException
	{
		Identificador devuelve = null;
		int esperados[] = { NAME };
		
		switch( siguienteToken.getKind() )
		{
			case NAME:
				
				consumir( NAME );
				
				//devuelve = identificador( tablaSimbolos ).getIdentificador();
				
				Identificador id = new Identificador( siguienteToken.getLexeme() );
				tablaSimbolos.setFichero( id );
				consumir( IDENTIFICADOR );
				
				devuelve = id;
				
				consumir( PUNTOCOMA );
				
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private Importacion importacion1( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		Importacion devuelve = new Importacion();
		int esperados[] = { IMPORT };
		
		switch( siguienteToken.getKind() )
		{
			case IMPORT:
				
				consumir( IMPORT );
				
				//Identificador id = identificador( tablaSimbolos ).getIdentificador();
				
				Identificador id = new Identificador( siguienteToken.getLexeme() );
				
				identificadorImportacionNoValido( siguienteToken , tablaSimbolos );
				importacionDuplicada(  siguienteToken , tablaSimbolos  );
				
				tablaSimbolos.addImportacion( id );
				consumir( IDENTIFICADOR );
				
				devuelve.addImportacion( id.getName() );
				
				importacion2( devuelve , tablaSimbolos );
				
				consumir( PUNTOCOMA );
				
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private Importacion importacion2( Importacion devuelve , TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { COMA , PUNTOCOMA };
		
		switch( siguienteToken.getKind() )
		{
			case COMA:
				
				consumir( COMA );
				
				//Identificador id = identificador( tablaSimbolos ).getIdentificador();
				
				Identificador id = new Identificador( siguienteToken.getLexeme() );
				
				identificadorImportacionNoValido( siguienteToken , tablaSimbolos );
				importacionDuplicada(  siguienteToken , tablaSimbolos  );
				
				tablaSimbolos.addImportacion( id );
				consumir( IDENTIFICADOR );
				
				devuelve.addImportacion( id.getName() );
				
				importacion2( devuelve , tablaSimbolos );
				
				break;
			case PUNTOCOMA:
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private List<FBF> formulas1( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { FORMULAS };
		List<FBF> devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case FORMULAS:
				
				consumir( FORMULAS );
				consumir( DOBLEPUNTO );
				
				devuelve = formulas2( tablaSimbolos );
				
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private List<FBF> formulas2( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NEGACION , TRUE , FALSE , PI , IDENTIFICADOR };
		List<FBF> devuelve = new ArrayList<>();
		
		switch( siguienteToken.getKind() )
		{
			case IDENTIFICADOR:
			case NEGACION:
			case FALSE:
			case TRUE:
			case PI:
				
				devuelve.add( fbf( tablaSimbolos ) );
				consumir( PUNTOCOMA );
				devuelve.addAll( formulas2( tablaSimbolos ) );
					
				break;
			case EOF:
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF fbf( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NEGACION , TRUE , FALSE , PI , IDENTIFICADOR };
		FBF devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case IDENTIFICADOR:
			case NEGACION:
			case FALSE:
			case TRUE:
			case PI:
				
				devuelve = expresion1( tablaSimbolos );
					
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF expresion1( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NEGACION , TRUE , FALSE , PI , IDENTIFICADOR };
		FBF devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case IDENTIFICADOR:
			case NEGACION:
			case FALSE:
			case TRUE:
			case PI:
				
				FBF izquierda = expresion2( tablaSimbolos );
				devuelve = operador1( izquierda , tablaSimbolos );
					
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF expresion2( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NEGACION , TRUE , FALSE , PI , IDENTIFICADOR };
		FBF devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case IDENTIFICADOR:
			case NEGACION:
			case FALSE:
			case TRUE:
			case PI:
				
				FBF izquierda = expresion3( tablaSimbolos );
				devuelve = operador2( izquierda , tablaSimbolos );
					
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF expresion3( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NEGACION , TRUE , FALSE , PI , IDENTIFICADOR };
		FBF devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case IDENTIFICADOR:
			case NEGACION:
			case FALSE:
			case TRUE:
			case PI:
				
				FBF izquierda = expresion4( tablaSimbolos );
				devuelve = operador3( izquierda , tablaSimbolos );
					
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF expresion4( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NEGACION , TRUE , FALSE , PI , IDENTIFICADOR };
		FBF devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case IDENTIFICADOR:
			case NEGACION:
			case FALSE:
			case TRUE:
			case PI:
				
				FBF izquierda = expresion5( tablaSimbolos );
				devuelve = operador4( izquierda , tablaSimbolos );
					
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF expresion5( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { NEGACION , IDENTIFICADOR , FALSE , TRUE , PI };
		FBF devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case NEGACION:
				
				consumir( NEGACION );
				
				FBF derecha = expresion5( tablaSimbolos );
				
				devuelve = new OperacionUnaria( derecha );
				
				break;
			case IDENTIFICADOR:
			case FALSE:
			case TRUE:
			case PI:
				
				devuelve = expresion6( tablaSimbolos );
					
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF expresion6( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { IDENTIFICADOR , FALSE , TRUE , PI };
		FBF devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case IDENTIFICADOR:
			case FALSE:
			case TRUE:
				
				devuelve = proposicion( tablaSimbolos );
				
				break;
			case PI:
				
				consumir( PI );
				
				devuelve = fbf( tablaSimbolos );
				
				consumir( PD );
					
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF operador1( FBF izquierda , TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { EQUIV , PUNTOCOMA , PD };
		FBF devuelve = izquierda;
		
		switch( siguienteToken.getKind() )
		{
			case EQUIV:
				
				Operador operador = new Operador( siguienteToken.getLexeme() );
				consumir( EQUIV );
				
				FBF derecha = expresion1( tablaSimbolos );
				
				devuelve = new OperacionBinaria( operador , izquierda , derecha );
				
				break;
			case PUNTOCOMA:
			case PD:
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF operador2( FBF izquierda , TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { IMPL , EQUIV , PUNTOCOMA , PD };
		FBF devuelve = izquierda;
		
		switch( siguienteToken.getKind() )
		{
			case IMPL:
				
				Operador operador = new Operador( siguienteToken.getLexeme() );
				consumir( IMPL );
				
				FBF derecha = expresion2( tablaSimbolos );
				
				devuelve = new OperacionBinaria( operador , izquierda , derecha );
				
				break;
			case PUNTOCOMA:
			case EQUIV:
			case PD:
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF operador3( FBF izquierda , TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { OR , IMPL , EQUIV , PUNTOCOMA , PD };
		FBF devuelve = izquierda;
		
		switch( siguienteToken.getKind() )
		{
			case OR:
				
				Operador operador = new Operador( siguienteToken.getLexeme() );
				consumir( OR );
				
				FBF derecha = expresion3( tablaSimbolos );
				
				devuelve = new OperacionBinaria( operador , izquierda , derecha );
				
				break;
			case PUNTOCOMA:
			case EQUIV:
			case IMPL:
			case PD:
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private FBF operador4( FBF izquierda , TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { AND , OR , IMPL , EQUIV , PUNTOCOMA , PD };
		FBF devuelve = izquierda;
		
		switch( siguienteToken.getKind() )
		{
			case AND:
				
				Operador operador = new Operador( siguienteToken.getLexeme() );
				consumir( AND );
				
				FBF derecha = expresion4( tablaSimbolos );
				
				devuelve = new OperacionBinaria( operador , izquierda , derecha );
				
				break;
			case PUNTOCOMA:
			case EQUIV:
			case IMPL:
			case OR:
			case PD:
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private Proposicion proposicion( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		int esperados[] = { TRUE , FALSE , IDENTIFICADOR };
		Proposicion devuelve = null;
		
		switch( siguienteToken.getKind() )
		{
			case FALSE: 
			case TRUE:
				
				devuelve = constante();
				
				break;
			case IDENTIFICADOR:

				//devuelve = identificador( tablaSimbolos );
				
				Identificador id = new Identificador( siguienteToken.getLexeme() );
				
				identificadorVariableNoValido( siguienteToken , tablaSimbolos );
				
				if( tablaSimbolos.getVariable( id.getName() ) == null )
				{
					tablaSimbolos.addVariable( id );
				}
				
				consumir( IDENTIFICADOR );
				
				devuelve = new IdentificadorExpresion( id );
				
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devuelve;
	}
	
	private Constante constante() throws SintaxException
	{
		int esperados[] = { TRUE , FALSE };
		Constante devolver = null;
		
		switch( siguienteToken.getKind() )
		{
			case FALSE: 
				
				devolver = new Constante( siguienteToken.getLexeme() );
				consumir( FALSE );
				
				break;
			case TRUE:
				
				devolver = new Constante( siguienteToken.getLexeme() );
				consumir( TRUE );
				
				break;
			default:
				throw new SintaxException( siguienteToken , esperados );
		}
		
		return devolver;
	}
	
//	private IdentificadorExpresion identificador( TablaSimbolos tablaSimbolos ) throws SintaxException
//	{
//		IdentificadorExpresion devolver = null;
//		int esperados[] = { IDENTIFICADOR };
//		
//		switch( siguienteToken.getKind() )
//		{
//			case IDENTIFICADOR: 
//				
//				Identificador id = new Identificador( siguienteToken.getLexeme() );
//				
//				devolver = new IdentificadorExpresion( id );
//				tablaSimbolos.addVariable( id );
//				
//				consumir( IDENTIFICADOR );
//				
//				break;
//			default:
//				throw new SintaxException( siguienteToken , esperados );
//		}
//		
//		return devolver;
//	}
	
	public AnalizadorSintactico( File file ) throws IOException
	{
		lexico = new AnalizadorLexico( file );
		siguienteToken = null;
	}
	
	public NodoAST analizar( TablaSimbolos tablaSimbolos ) throws SintaxException, SemanticException
	{
		NodoAST AST;
		
		siguienteToken = lexico.siguienteToken();
		
		tablaSimbolos.createScope();
		
		AST = teoria1( tablaSimbolos );
		
		tablaSimbolos.deleteScope();
		
		if( siguienteToken.getKind() == EOF )
		{
		}
		
		return AST;
	}
}
