package libClases.Compilador.Lexico;

/**
 * Interfaz que define los ids de las distintas categorias lexicas.
 *
 */
public interface Constantes
{
	public int MISMATCH = -1;
	
	public int EOF = 0;
	
	public int IDENTIFICADOR = 1;

	public int FORMULAS = 2;
	
	public int NEGACION = 3;

	public int TRUE = 4;
	
	public int FALSE = 5;
	
	public int AND = 6;
	
	public int OR = 7;
	
	public int IMPL = 8;
	
	public int EQUIV = 9;

	public int DOBLEPUNTO = 10;

	public int NAME = 11;
	
	public int IMPORT = 12;
	
	public int COMA = 13;
	
	public int PD = 14;
	
	public int PI = 15;
	
	public int PUNTOCOMA = 16;
	
	public int BOOLEAN = 17;
	
	public int IGNORAR = 18;
}
