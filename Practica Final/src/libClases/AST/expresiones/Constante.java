package libClases.AST.expresiones;

import java.util.ArrayList;
import java.util.List;

import libClases.Compilador.Lexico.Constantes;
import libClases.GeneracionCodigo.Clausula;
import libClases.GeneracionCodigo.Literal;

public class Constante extends Proposicion implements Constantes
{
	private boolean value;
		
	public Constante(String lexeme) 
	{
		this.value = Boolean.parseBoolean(lexeme);
	}
	
	public Constante(boolean value) 
	{
		this.value = value;
	}
		
	public boolean getValue() 
	{
		return this.value;
	}
	
	@Override
	public String toString()
	{
	    return String.valueOf(value);
	}
	
	@Override
	public String toGraphViz()
	{
	    return "n" + hashCode() + " [label=\"" + value + "\"];\n";
	}

	@Override
	public FBF optimizar()
	{
		return this;
	}
	
	@Override
	public List<Clausula> toClausal()
	{
	    List<Clausula> clausulas = new ArrayList<>();

	    Clausula clausula = new Clausula();
	    clausula.addLiteral(new Literal(this));

	    clausulas.add(clausula);

	    return clausulas;
	}
}
