package libClases.AST.expresiones;

import libClases.AST.NodoAST;

public class Formula extends NodoAST
{
    private FBF formula;

    public Formula(  FBF formula  )
    {
    	this.formula = formula;
    }

    public FBF getFormula()
    {
        return formula;
    }

    @Override
    public String toGraphViz()
    {
        return formula.toGraphViz();
    }

	@Override
	public NodoAST optimizar()
	{
		return this;
	}
}
