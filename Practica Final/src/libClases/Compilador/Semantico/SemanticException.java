package libClases.Compilador.Semantico;

import libClases.Compilador.Lexico.Token;

public class SemanticException extends Exception
{
	private static final long serialVersionUID = 8318848237596856683L;
	public static final int LIBRARY_NAME_EXCEPTION = 1;
	public static final int VARIABLE_NAME_EXCEPTION = 2;
	public static final int DUPLICATED_LIBRARY_EXCEPTION = 3;
	private String msg;

	public SemanticException(int code, Token token) 
	{
		this.msg = "Parse exception at row "+token.getRow();
		msg += ", column "+token.getColumn()+".\n";
		msg += getExplanationForCode(code)+"\n";
	}
	
	public String toString() 
	{
		return this.msg;
	}
	
	private static String getExplanationForCode(int code) 
	{
		switch(code) 
		{
			case LIBRARY_NAME_EXCEPTION:
				return "  Library name is already use.";
			case VARIABLE_NAME_EXCEPTION:
				return "  Variable name is already use.";
			case DUPLICATED_LIBRARY_EXCEPTION:
				return "  Duplicated library.";
			default: return "";
		}
	}
}
