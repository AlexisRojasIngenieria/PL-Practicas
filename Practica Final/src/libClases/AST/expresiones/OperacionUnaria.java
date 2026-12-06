package libClases.AST.expresiones;

import java.util.ArrayList;
import java.util.List;

import libClases.Compilador.Lexico.Constantes;
import libClases.GeneracionCodigo.Clausula;
import libClases.GeneracionCodigo.Literal;

public class OperacionUnaria extends FBF implements Constantes
{
	private Operador op;
	private FBF exp;
	
	private String invertirOperador( String operador )
	{
		String devuelve = "";
		
		switch( operador )
		{
			case "and":
				devuelve = "or";
				break;
			case "or":
				devuelve = "and";
				break;
			case "^":
				devuelve = "v";
				break;
			case "v":
				devuelve = "^";
				break;
		}
		
		return devuelve;
	}
	
	private FBF morgan()
	{
		FBF formula = this;
		
		if( exp instanceof OperacionBinaria )
	    {
	    	OperacionBinaria opBin = ( OperacionBinaria ) exp;
	    	
	    	FBF interior = opBin.condicional();
	    	
	    	if(interior instanceof OperacionBinaria)
	        {
	            opBin = (OperacionBinaria) interior;
	            String operador = opBin.getOperator().getOperador();
	            
	            if(operador.equals("^") || operador.equals("and") ||
	               operador.equals("v") || operador.equals("or"))
	            {
	                formula = new OperacionBinaria(
	                    new Operador(invertirOperador(operador)),
	                    new OperacionUnaria( opBin.getLeftExpression() ),
	                    new OperacionUnaria( opBin.getRightExpression() )
	                );
	            }
	        }
	        else
	        {
	            formula = new OperacionUnaria( interior );
	        }
	    }
		else if( exp instanceof OperacionUnaria )
		{
		    OperacionUnaria opUnaria = (OperacionUnaria) exp;
		    formula = opUnaria.getExpression();
		}
		
		return formula;
	}
	
	public OperacionUnaria( FBF exp) 
	{
		this.op = new Operador( "~" );
		this.exp = exp;
	}
	
	public Operador getOperator() 
	{
		return this.op;
	}
	
	public FBF getExpression() 
	{
		return this.exp;
	}

	@Override
	public String toGraphViz()
	{
	    String dot = "";

	    dot += "n" + hashCode() + " [label=\"" + op.getOperador() + "\"];\n";

	    dot += exp.toGraphViz();

	    dot += "n" + hashCode() + " -> n" + exp.hashCode()
	        + ";\n";

	    return dot;
	}
	
	@Override
	public FBF optimizar()
	{
		FBF exOptima = (FBF) exp.optimizar(),
			devuelve = new OperacionUnaria( exOptima );
		
		if( exOptima instanceof OperacionUnaria )
		{
			OperacionUnaria operador = (OperacionUnaria) exOptima;
			devuelve = operador.exp; 
		}
		else if( exOptima instanceof Constante )
		{
			Constante constante = (Constante) exOptima;
			
			if( constante.getValue() )
			{
				devuelve = new Constante( false );
			}
			else
			{
				devuelve = new Constante( true );
			}
		}
		
		return devuelve;
	}
	
	@Override
	public List<Clausula> toClausal()
	{
	    List<Clausula> clausulas = new ArrayList<>();

	    FBF formula = morgan();

	    if(formula instanceof OperacionBinaria)
	    {
	        OperacionBinaria opBin = (OperacionBinaria) formula;
	        formula = opBin.absorcion();
	    }
	    
	    if(formula instanceof OperacionBinaria)
	    {
	        OperacionBinaria opBin = (OperacionBinaria) formula;
	        formula = opBin.distributiva();
	    }
	    
	    if(formula != this)
	    {
	        clausulas = formula.toClausal();
	    }
	    else if(exp instanceof Proposicion)
	    {
	        Clausula clausula = new Clausula();
	        clausula.addLiteral(new Literal((Proposicion) exp, true));
	        clausulas.add(clausula);
	    }

	    return clausulas;
	}
}
