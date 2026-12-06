package libClases.AST.expresiones;

import java.util.ArrayList;
import java.util.List;

import libClases.AST.estructuras.Identificador;
import libClases.GeneracionCodigo.Clausula;
import libClases.GeneracionCodigo.Literal;

public class IdentificadorExpresion extends Proposicion
{
	private Identificador var;
	
	public IdentificadorExpresion( Identificador id ) 
	{
		this.var = id;
	}
	
	public Identificador getIdentificador() 
	{
		return this.var;
	}

	@Override
	public String toString()
	{
	    return var.getName();
	}
	
	@Override
	public String toGraphViz()
	{
	    return "n" + hashCode() + " [label=\"" + var.getName() + "\"];\n";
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
