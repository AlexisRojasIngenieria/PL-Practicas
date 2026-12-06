package libClases.AST.expresiones;

import java.util.ArrayList;
import java.util.List;

import libClases.Compilador.Lexico.Constantes;
import libClases.GeneracionCodigo.Clausula;

public class OperacionBinaria extends FBF implements Constantes
{
	private Operador op;
	
	private FBF left;
	private FBF right;
	
	public FBF condicional()
	{
		FBF rightCond = right,
			leftCond = left,
			formula = this;

	    if(left instanceof OperacionBinaria)
	    {
	        leftCond = ((OperacionBinaria) left).condicional();
	    }

	    if(right instanceof OperacionBinaria)
	    {
	        rightCond = ((OperacionBinaria) right).condicional();
	    }
		
	    if( leftCond != left || rightCond != right )
	    {
	        formula = new OperacionBinaria( op , leftCond , rightCond );
	    }
	    
	    String operador = op.getOperador();
		
		if( operador.equals( "->" ) || operador.equals( "impl" ) )
		{
			formula = new OperacionBinaria( new Operador( "v" ) , new OperacionUnaria( leftCond ) , rightCond );
		}
		else if( operador.equals( "<->" ) || operador.equals( "equiv" ) )
		{
			FBF operacionIzquierda = new OperacionBinaria( new Operador( "->" ) , leftCond , rightCond ),
				operacionDerecha = new OperacionBinaria( new Operador( "->" ) , rightCond , leftCond );
				
			formula = new OperacionBinaria( new Operador( "^" ) , operacionIzquierda , operacionDerecha );
			formula = ( (OperacionBinaria) formula ).condicional();
		}
	
		return formula;
	}
	
	public FBF absorcion()
	{
	    FBF rightAbs = right,
	    	leftAbs = left,
	    	formula = this;

	    if(left instanceof OperacionBinaria)
	    {
	        leftAbs = ((OperacionBinaria) left).absorcion();
	    }

	    if(right instanceof OperacionBinaria)
	    {
	        rightAbs = ((OperacionBinaria) right).absorcion();
	    }

	    if( leftAbs != left || rightAbs != right )
	    {
	        formula = new OperacionBinaria( op, leftAbs , rightAbs );
	    }

	    String operadorPadre = op.getOperador();

	    if( rightAbs instanceof OperacionBinaria )
	    {
	        OperacionBinaria derecha = (OperacionBinaria) rightAbs;
	        String operadorHijo = derecha.getOperator().getOperador();

	        boolean operadoresAbsorcion = ( ( operadorPadre.equals("v") || operadorPadre.equals("or") ) && ( operadorHijo.equals("^") || operadorHijo.equals("and") ) ) ||
	        							  ( (operadorPadre.equals("^") || operadorPadre.equals("and")) && ( operadorHijo.equals("v") || operadorHijo.equals("or") ) );

	        if( operadoresAbsorcion && leftAbs instanceof IdentificadorExpresion )
	        {
	            IdentificadorExpresion idPadre = (IdentificadorExpresion) leftAbs;

	            if( derecha.getLeftExpression() instanceof IdentificadorExpresion )
	            {
	                IdentificadorExpresion idHijo = ( IdentificadorExpresion ) derecha.getLeftExpression();

	                if( idPadre.getIdentificador().getName().equals(idHijo.getIdentificador().getName() ) )
	                {
	                    formula = leftAbs;
	                }
	            }

	            if( derecha.getRightExpression() instanceof IdentificadorExpresion )
	            {
	                IdentificadorExpresion idHijo = ( IdentificadorExpresion ) derecha.getRightExpression();

	                if( idPadre.getIdentificador().getName().equals(idHijo.getIdentificador().getName() ) )
	                {
	                    formula = leftAbs;
	                }
	            }
	        }
	    }

	    if(leftAbs instanceof OperacionBinaria)
	    {
	        OperacionBinaria izquierda = (OperacionBinaria) leftAbs;
	        String operadorHijo = izquierda.getOperator().getOperador();

	        boolean operadoresAbsorcion = ( ( operadorPadre.equals("v") || operadorPadre.equals("or") ) && ( operadorHijo.equals("^") || operadorHijo.equals("and") ) ) ||
	        							  ( ( operadorPadre.equals("^") || operadorPadre.equals("and")) && ( operadorHijo.equals("v") || operadorHijo.equals("or") ) );

	        if( operadoresAbsorcion && rightAbs instanceof IdentificadorExpresion )
	        {
	            IdentificadorExpresion idPadre = (IdentificadorExpresion) rightAbs;

	            if( izquierda.getLeftExpression() instanceof IdentificadorExpresion )
	            {
	                IdentificadorExpresion idHijo = ( IdentificadorExpresion ) izquierda.getLeftExpression();

	                if( idPadre.getIdentificador().getName().equals(idHijo.getIdentificador().getName() ) )
	                {
	                    formula = rightAbs;
	                }
	            }

	            if( izquierda.getRightExpression() instanceof IdentificadorExpresion )
	            {
	                IdentificadorExpresion idHijo = (IdentificadorExpresion) izquierda.getRightExpression();

	                if( idPadre.getIdentificador().getName().equals(idHijo.getIdentificador().getName() ) )
	                {
	                    formula = rightAbs;
	                }
	            }
	        }
	    }

	    return formula;
	}
	
	public FBF distributiva()
	{
	    FBF rightDist = right,
	    	leftDist = left,
	    	formula = this;

	    if( left instanceof OperacionBinaria )
	    {
	        leftDist = ( ( OperacionBinaria ) left ).distributiva();
	    }

	    if(right instanceof OperacionBinaria)
	    {
	        rightDist = ( ( OperacionBinaria ) right ).distributiva();
	    }

	    if( leftDist != left || rightDist != right )
	    {
	        formula = new OperacionBinaria( op , leftDist , rightDist );
	    }

	    String operadorPadre = op.getOperador();

	    if( operadorPadre.equals( "v" ) || operadorPadre.equals( "or" ) )
	    {
	        if( rightDist instanceof OperacionBinaria )
	        {
	            OperacionBinaria derecha = ( OperacionBinaria ) rightDist;
	            String operadorDerecha = derecha.getOperator().getOperador();

	            if( operadorDerecha.equals( "^" ) || operadorDerecha.equals( "and" ) )
	            {
	                FBF izquierdaNueva = new OperacionBinaria( new Operador("v") , leftDist , derecha.getLeftExpression() );
	                FBF derechaNueva = new OperacionBinaria( new Operador("v") , leftDist , derecha.getRightExpression() );
	                formula = new OperacionBinaria( new Operador("^") , izquierdaNueva , derechaNueva );
	            }
	        }

	        if( leftDist instanceof OperacionBinaria )
	        {
	            OperacionBinaria izquierda = (OperacionBinaria) leftDist;
	            String operadorIzquierda = izquierda.getOperator().getOperador();

	            if( operadorIzquierda.equals( "^" ) || operadorIzquierda.equals( "and" ) )
	            {
	                FBF izquierdaNueva = new OperacionBinaria( new Operador("v") , izquierda.getLeftExpression() , rightDist );
	                FBF derechaNueva = new OperacionBinaria( new Operador("v") , izquierda.getRightExpression() , rightDist );
	                formula = new OperacionBinaria( new Operador("^") , izquierdaNueva , derechaNueva );
	            }
	        }
	    }

	    return formula;
	}
	
	public OperacionBinaria( Operador op , FBF left , FBF right ) 
	{
		this.op = op;
		this.left = left;
		this.right = right;
	}
	
	public Operador getOperator() 
	{
		return this.op;
	}
	
	public FBF getLeftExpression() 
	{
		return this.left;
	}
	
	public FBF getRightExpression() 
	{
		return this.right;
	}

	@Override
	public String toGraphViz()
	{
	    String dot = "";

	    String nodo = "\"n" + hashCode() + "\"";
	    String nodoIzquierda = "\"n" + left.hashCode() + "\"";
	    String nodoDerecha = "\"n" + right.hashCode() + "\"";

	    dot += nodo + " [label=\"" + op.getOperador() + "\"];\n";

	    dot += left.toGraphViz();
	    dot += right.toGraphViz();

	    dot += nodo + " -> " + nodoIzquierda
	        + ";\n";

	    dot += nodo + " -> " + nodoDerecha
	        + ";\n";

	    dot += "{ rank=same; " + nodoIzquierda + " -> " + nodoDerecha
	        + " [style=invis, weight=100]; }\n";

	    return dot;
	}
	
	@Override
	public FBF optimizar()
	{
		FBF rightOpt = (FBF) right.optimizar(),
			leftOpt = (FBF) left.optimizar(), 
			devuelve = new OperacionBinaria( op , leftOpt , rightOpt );
		
		String operador = op.getOperador();
		
		if( leftOpt instanceof Constante && rightOpt instanceof Constante )
		{
			Constante constanteRight = ( Constante ) rightOpt,
					  constanteLeft = ( Constante ) leftOpt;
			
			if( operador.equals( "or" ) || operador.equals( "v" ) )
			{
				devuelve = new Constante( constanteLeft.getValue() || constanteRight.getValue() );
			}
			else if( operador.equals( "and" ) || operador.equals( "^" ) )
			{
				devuelve = new Constante( constanteLeft.getValue() && constanteRight.getValue() );
			}
			else if( operador.equals( "->" ) || operador.equals( "impl" ) )
			{
				devuelve = new Constante( !constanteLeft.getValue() || constanteRight.getValue() );
			}
			else if( operador.equals( "<->" ) || operador.equals( "equiv" ) )
			{
				devuelve = new Constante( constanteLeft.getValue() == constanteRight.getValue() );
			}
		}
		else if( leftOpt instanceof Constante )
		{
			Constante constanteLeft = ( Constante ) leftOpt;
			
			if( operador.equals( "or" ) || operador.equals( "v" ) )
			{
				if( constanteLeft.getValue() )
				{
					devuelve = new Constante( true );
				}
				else
				{
					devuelve = rightOpt;
				}
			}
			else if( operador.equals( "and" ) || operador.equals( "^" ) )
			{
				if( constanteLeft.getValue() )
				{
					devuelve = rightOpt;
				}
				else
				{
					devuelve = new Constante( false );
				}
			}
			else if( operador.equals( "->" ) || operador.equals( "impl" ) )
			{
				if( constanteLeft.getValue() )
				{
					devuelve = rightOpt;
				}
				else
				{
					devuelve = new Constante( true );
				}
			}
			else if( operador.equals( "<->" ) || operador.equals( "equiv" ) )
			{
				if( constanteLeft.getValue() )
				{
					devuelve = rightOpt;
				}
				else
				{
					devuelve = new OperacionUnaria( rightOpt );
				}
			}
		}
		else if( rightOpt instanceof Constante )
		{
			Constante constanteRight = ( Constante ) rightOpt;
			
			if( operador.equals( "or" ) || operador.equals( "v" ) )
			{
				if( constanteRight.getValue() )
				{
					devuelve = new Constante( true );
				}
				else
				{
					devuelve = leftOpt;
				}
			}
			else if( operador.equals( "and" ) || operador.equals( "^" ) )
			{
				if( constanteRight.getValue() )
				{
					devuelve = leftOpt;
				}
				else
				{
					devuelve = new Constante( false );
				}
			
			}
			else if( operador.equals( "->" ) || operador.equals( "impl" ) )
			{
				if( constanteRight.getValue() )
				{
					devuelve = new Constante( true );
				}
				else
				{
					devuelve = new OperacionUnaria( leftOpt );
				}
			}
			else if( operador.equals( "<->" ) || operador.equals( "equiv" ) )
			{
				if( constanteRight.getValue() )
				{
					devuelve = leftOpt;
				}
				else
				{
					devuelve = new OperacionUnaria( leftOpt );
				}
			}
		}
		else if( leftOpt instanceof OperacionUnaria && rightOpt instanceof IdentificadorExpresion )
		{
			IdentificadorExpresion id = (IdentificadorExpresion) rightOpt;
			OperacionUnaria opUnario = (OperacionUnaria) leftOpt;
			
			if( opUnario.getExpression() instanceof IdentificadorExpresion )
			{
				IdentificadorExpresion idOp = (IdentificadorExpresion) opUnario.getExpression();
				
				if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
					( operador.equals( "and" ) || operador.equals( "^" ) ) )
				{
					devuelve = new Constante( false );
				}
				else if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
						 ( operador.equals( "or" ) || operador.equals( "v" ) ) )
				{
					devuelve = new Constante( true );
				}
				else if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
						 ( operador.equals( "->" ) || operador.equals( "impl" ) ) )
				{
					devuelve = rightOpt;
				}
				else if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
						 ( operador.equals( "<->" ) || operador.equals( "equiv" ) ) )
				{
					devuelve = new Constante( false );
				}
			}
		}
		else if( leftOpt instanceof IdentificadorExpresion && rightOpt instanceof OperacionUnaria )
		{
			IdentificadorExpresion id = (IdentificadorExpresion) leftOpt;
			OperacionUnaria opUnario = (OperacionUnaria) rightOpt;
			
			if( opUnario.getExpression() instanceof IdentificadorExpresion )
			{
				IdentificadorExpresion idOp = (IdentificadorExpresion) opUnario.getExpression();
				
				if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
					( operador.equals( "and" ) || operador.equals( "^" ) ) )
				{
					devuelve = new Constante( false );
				}
				else if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
						 ( operador.equals( "or" ) || operador.equals( "v" ) ) )
				{
					devuelve = new Constante( true );
				}
				else if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
						 ( operador.equals( "->" ) || operador.equals( "impl" ) ) )
				{
					devuelve = rightOpt;
				}
				else if( idOp.getIdentificador().getName().equals( id.getIdentificador().getName() ) && 
						 ( operador.equals( "<->" ) || operador.equals( "equiv" ) ) )
				{
					devuelve = new Constante( false );
				}
			}
		}
		else if( leftOpt instanceof IdentificadorExpresion && rightOpt instanceof IdentificadorExpresion )
		{
			IdentificadorExpresion idRight = (IdentificadorExpresion) rightOpt,
								   idLeft = (IdentificadorExpresion) leftOpt;
			
			if( idRight.getIdentificador().getName().equals( idLeft.getIdentificador().getName() ) )
			{
				if( operador.equals( "and" ) || operador.equals( "^" ) || 
					operador.equals( "or" ) || operador.equals( "v" ) )
				{
					devuelve = idLeft;
				}
				else if( operador.equals( "->" ) || operador.equals( "impl" ) || 
						 operador.equals( "<->" ) || operador.equals( "equiv" ) )
				{
					devuelve = new Constante( true );
				}
			}
		}
		
		return devuelve;
	}
	
	@Override
	public List<Clausula> toClausal()
	{
	    List<Clausula> clausulas = new ArrayList<>();

	    FBF formula = condicional();

	    if(formula instanceof OperacionBinaria)
	    {
	        formula = ((OperacionBinaria) formula).absorcion();
	    }

	    if(formula instanceof OperacionBinaria)
	    {
	        formula = ((OperacionBinaria) formula).distributiva();
	    }

	    if(formula != this)
	    {
	        clausulas = formula.toClausal();
	    }
	    else
	    {
	        String operador = op.getOperador();

	        if(operador.equals("^") || operador.equals("and"))
	        {
	            clausulas.addAll(left.toClausal());
	            clausulas.addAll(right.toClausal());
	        }
	        else if(operador.equals("v") || operador.equals("or"))
	        {
	            List<Clausula> clausulasIzq = left.toClausal();
	            List<Clausula> clausulasDer = right.toClausal();

	            for(int i = 0; i < clausulasIzq.size(); i++)
	            {
	                for(int j = 0; j < clausulasDer.size(); j++)
	                {
	                    Clausula clausula = new Clausula();

	                    for(int k = 0; k < clausulasIzq.get(i).getLiterales().size(); k++)
	                    {
	                        clausula.addLiteral(clausulasIzq.get(i).getLiterales().get(k));
	                    }

	                    for(int k = 0; k < clausulasDer.get(j).getLiterales().size(); k++)
	                    {
	                        clausula.addLiteral(clausulasDer.get(j).getLiterales().get(k));
	                    }

	                    clausulas.add(clausula);
	                }
	            }
	        }
	    }

	    return clausulas;
	}
}
