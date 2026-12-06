package libClases.Compilador.Lexico;

public class LexicalError extends Error 
{

	private static final long serialVersionUID = 20170001L;
	private char source;
	private int row;
	private int column;
	
	public LexicalError( char source, int row, int column ) 
	{
		this.source = source;
		this.row = row;
		this.column = column;
	}
	
	@Override
	public String toString() 
	{
		return "Error l�xico: car�cter "+source+" [Fila "+row+", Column "+column+"]\n";
	}
}
