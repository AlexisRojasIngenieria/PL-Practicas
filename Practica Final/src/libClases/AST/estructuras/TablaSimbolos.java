package libClases.AST.estructuras;

import java.util.*;

public class TablaSimbolos
{
	private Stack<Hashtable<String, Identificador>> stackImportaciones;
	private Stack<Hashtable<String, Identificador>> stackVariables;
	private Identificador fichero;

	public TablaSimbolos() 
	{
		this.stackImportaciones = new Stack<Hashtable<String, Identificador>>();
		this.stackVariables = new Stack<Hashtable<String, Identificador>>();
	}
	
	public void createScope() 
	{
		this.stackImportaciones.push(new Hashtable<String, Identificador>());
		this.stackVariables.push(new Hashtable<String, Identificador>());
	}

	public void deleteScope() 
	{
		this.stackImportaciones.pop();
		this.stackVariables.pop();
	}
	
	public void setFichero( Identificador id ) 
	{
	    this.fichero = id;
	}
	
	public Identificador getFichero() 
	{
		return fichero;
	}
	
	public void addImportacion( Identificador id ) 
	{
	    this.stackImportaciones.lastElement().put(id.getName(), id);
	}
	
	public Identificador getImportacion(String name) 
	{
		int size = this.stackImportaciones.size();
		for (int i = size - 1; i >= 0; i--) 
		{
			Hashtable<String, Identificador> table = this.stackImportaciones.elementAt(i);
			if (table.containsKey(name)) return (Identificador) table.get(name);
		}
		return null;
	}
	
	public void addVariable( Identificador id ) 
	{
	    this.stackVariables.lastElement().put(id.getName(), id);
	}
	
	public Identificador getVariable(String name) 
	{
		int size = this.stackVariables.size();
		for (int i = size - 1; i >= 0; i--) 
		{
			Hashtable<String, Identificador> table = this.stackVariables.elementAt(i);
			if (table.containsKey(name)) return (Identificador) table.get(name);
		}
		return null;
	}
}
