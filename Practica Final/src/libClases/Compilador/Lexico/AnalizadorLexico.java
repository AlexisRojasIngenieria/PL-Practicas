package libClases.Compilador.Lexico;

import java.io.File;
import java.io.IOException;

import libClases.Compilador.BufferedCharStream;

public class AnalizadorLexico implements Constantes
{
	private BufferedCharStream stream;
	private StringBuffer tanteo;
	private StringBuffer lexema;
	private int nodoActual;
	private int nodoFinal;
	
	private Token obtenerToken()
	{
		lexema.delete( 0 , lexema.length() );
		tanteo.delete( 0 , tanteo.length() );
		nodoFinal = -1;
		nodoActual = 0;
		
		char caracter = stream.getNextChar();
		
		int columna = stream.getColumn(),
			fila = stream.getRow();
		
		boolean parar = false;
		
		Token token = null;
		
		while( !parar )
		{
			nodoActual = reconoceCaracter( caracter );
			
			if( nodoActual != -1 )
			{
				tanteo.append( caracter );
				
				if( esFinal( nodoActual ) )
				{
					nodoFinal = nodoActual;
					lexema.append( tanteo.toString() );
					tanteo.delete( 0 , tanteo.length() );
				}
				
				if( caracter != '\0' )
				{
					caracter = stream.getNextChar();
				}
				else
				{
					parar = true; //Llegamos al final del fichero.
				}
			}
			else
			{
				parar = true;
			}
		}
		
		if( nodoFinal != -1 )
		{	
			stream.retract( 1 + tanteo.length() );
			int tipo = obtenerTipo( lexema.toString() );
			
			if( tipo != IGNORAR )
			{
				token = new Token( tipo , lexema.toString() , fila , columna );
			}
		}
		else
		{
			stream.retract( tanteo.length() );
			throw new LexicalError( caracter , fila , columna );
		}
		
		return token;
	}
	
	private int reconoceCaracter( char caracter )
	{
		int estado = -1;
		
		switch( nodoActual )
		{
			case 0:
				
				if( ( caracter >= 'a' && caracter <= 'z' ) || ( caracter >= 'A' && caracter <= 'Z' ) )
				{
					estado = 1;
				}
				else if( caracter == '<' )
				{
					estado = 2;
				}
				else if( caracter == '-' )
				{
					estado = 3;
				}
				else if( caracter == '\n' || caracter == '\r' || caracter == '\t' || 
						 caracter == ' ' || caracter == '\0' || caracter == ',' || caracter == '(' || 
						 caracter == ')' || caracter == ';' || caracter == ':' || caracter == '~' || 
						 caracter == '^' )
				{
					estado = 4;
				}
					
				
				break;
			case 1:
				
				if( ( caracter >= 'a' && caracter <= 'z' ) || ( caracter >= 'A' && caracter <= 'Z' ) || 
					( caracter >= '0' && caracter <= '9' ) )
				{
					estado = 1;
				}
				
				break;
			case 2:
				
				if( caracter == '-' )
				{
					estado = 3;
				}
				
				break;
			case 3:
				
				if( caracter == '>' )
				{
					estado = 4;
				}
				
				break;
		}
		
		return estado;
	}
	
	private int obtenerTipo( String lexema )
	{
		int tipo;
		
		switch( lexema )
		{
			case " ":
			case "\t":
			case "\r":
			case "\n":
			
				tipo = IGNORAR;
			
				break;
			case "\0":
			
				tipo = EOF;
			
				break;
			case "false":
				
				tipo = FALSE;
				
				break;
			case "true":
				
				tipo = TRUE;
				
				break;
			case "and":
			case "^":
				
				tipo = AND;
				
				break;
			case "or":
			case "v":
				
				tipo = OR;
				
				break;
			case "impl":
			case "->":
				
				tipo = IMPL;
				
				break;
			case "equiv":
			case "<->":
				
				tipo = EQUIV;
				
				break;
			case "import":
				
				tipo = IMPORT;
				
				break;
			case "name":
	
				tipo = NAME;
	
				break;
			case "formulas":
	
				tipo = FORMULAS;
	
				break;
			case ",":
				
				tipo = COMA;
				
				break;
			case "(":
				
				tipo = PI;
				
				break;
			case ")":
				
				tipo = PD;
				
				break;
			case ";":
				
				tipo = PUNTOCOMA;
				
				break;
			case ":":
				
				tipo = DOBLEPUNTO;
				
				break;
			case "~":
				
				tipo = NEGACION;
				
				break;
			default:
				
				tipo = IDENTIFICADOR;
				
				break;
		}
		
		return tipo;
	}
	
	private boolean esFinal( int nodoFinal )
	{
		boolean esFinal = false;
		
		switch( nodoFinal )
		{
			case 1: 
				
				esFinal = true;
				
				break;
			case 4: 
				
				esFinal = true;
				
				break;
		}
		
		return esFinal;
	}
	
	public AnalizadorLexico( File file ) throws IOException
	{
		stream = new BufferedCharStream(file);
		lexema = new StringBuffer();
		tanteo = new StringBuffer();
	}
	
	public Token siguienteToken()
	{
		Token token = null;
		
		do
		{
			token = obtenerToken();
		}	
		while( token == null );
		
		return token;
	}
}
