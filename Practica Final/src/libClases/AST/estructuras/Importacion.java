package libClases.AST.estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import libClases.AST.NodoAST;

public class Importacion extends NodoAST
{
	private List<String> imported;
	
	public Importacion() 
	{
		this.imported = new ArrayList<>();
	}
	
	public void addImportacion(String libname) 
	{
		if(!imported.contains(libname)) this.imported.add(libname);
	}

	public String[] getImportedList() 
	{
		Object[] obj = imported.toArray();
		String[] imp = new String[obj.length];
		for(int i=0; i<imp.length; i++) imp[i] = (String) obj[i];
		return imp;
	}
	
	@Override
	public String toGraphViz()
	{
	    String dot = "";

	    for(String imp : imported)
	    {
	        int idNodo = Objects.hash(hashCode(), imp);

	        dot += "n" + idNodo + " [label=\"" + imp + "\"];\n";
	    }

	    return dot;
	}

	@Override
	public NodoAST optimizar()
	{
		return this;
	}
}
