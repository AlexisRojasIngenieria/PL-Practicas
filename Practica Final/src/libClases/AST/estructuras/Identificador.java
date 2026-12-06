package libClases.AST.estructuras;

import libClases.AST.NodoAST;

public class Identificador extends NodoAST
{
	private String name;

	public Identificador( String name ) 
	{
		this.name = name.toString();
	}
	
	public String getName() 
	{
		return this.name;
	}
	
	public boolean equals(String id) 
	{
		return this.name.equals(id);
	}

	@Override
	public String toGraphViz()
	{
	    return "n" + hashCode() + " [label=\"" + name + "\"];\n";
	}

	@Override
	public NodoAST optimizar()
	{
		return this;
	}
}
